import json
import time
import threading
from collections import defaultdict
from datetime import datetime
from scapy.all import sniff, IP, TCP, UDP
import joblib
import numpy as np
import pandas as pd  # needed for DataFrame creation
from sklearn.preprocessing import StandardScaler

# Load configuration
with open('config.json') as f:
    config = json.load(f)

INTERFACE = config['interface']
EXCLUDED_IPS = set(config['excluded_ips'])

# Load trained model and preprocessing tools
model = joblib.load('optimized_random_forest_model_v3.pkl')
scaler = joblib.load('scaler_rf_v3.pkl')
selected_features = joblib.load('selected_features_rf_v3.pkl')
label_encoders = joblib.load('label_encoders_rf_v3.pkl')

# Initialize data structures
lock = threading.Lock()
summary = {
    'total_packets': 0,
    'anomalous_packets': 0,
    'anomalous_ips': set()
}

def extract_features(packet):
    features = {}
    # Basic example; expand to match your training features
    features['Frame Length'] = len(packet)
    if IP in packet:
        ip_layer = packet[IP]
        features['Src IP'] = ip_layer.src
        features['Dst IP'] = ip_layer.dst
        features['Protocol'] = ip_layer.proto
    else:
        return None  # Non-IP packet, ignore
    if TCP in packet or UDP in packet:
        transport_layer = packet[TCP] if TCP in packet else packet[UDP]
        features['Src Port'] = transport_layer.sport
        features['Dst Port'] = transport_layer.dport
    else:
        features['Src Port'] = 0
        features['Dst Port'] = 0

    # TODO: Add other features you used in training, such as:
    # 'Flow Count', 'Payload Size', 'Payload Entropy', 'Inter Arrival Time', etc.
    # For now, default them to zero or implement extraction.

    # For demonstration, fill missing selected features with zeros
    for feat in selected_features:
        if feat not in features:
            features[feat] = 0

    return features

def process_packet(packet):
    features = extract_features(packet)
    if features is None:
        return

    src_ip = features['Src IP']
    dst_ip = features['Dst IP']

    if src_ip in EXCLUDED_IPS or dst_ip in EXCLUDED_IPS:
        return

    # Encode categorical features with saved LabelEncoders
    for col in ['Src IP', 'Dst IP']:
        le = label_encoders.get(col)
        if le:
            try:
                features[col] = le.transform([features[col]])[0]
            except ValueError:
                features[col] = -1  # Unknown label
        else:
            features[col] = -1

    # Prepare feature vector
    feature_vector = [features.get(feat, 0) for feat in selected_features]

    # Convert to DataFrame to avoid scaler warning
    feature_vector_df = pd.DataFrame([feature_vector], columns=selected_features)

    # Scale features
    feature_vector_scaled = scaler.transform(feature_vector_df)

    # Predict with model
    prediction = model.predict(feature_vector_scaled)[0]

    with lock:
        summary['total_packets'] += 1
        if prediction == 1:
            summary['anomalous_packets'] += 1
            summary['anomalous_ips'].add(src_ip)

def report_summary():
    while True:
        time.sleep(300)      # CHANGE TO TEST THE OUTPUT IN SECONDS
        with lock:
            report = {
                'timestamp': datetime.utcnow().isoformat(),
                'total_packets': summary['total_packets'],
                'anomalous_packets': summary['anomalous_packets'],
                'anomalous_ips': list(summary['anomalous_ips'])
            }
            with open('ids_report.json', 'a') as f:
                json.dump(report, f)
                f.write('\n')
            # Reset summary for next interval
            summary['total_packets'] = 0
            summary['anomalous_packets'] = 0
            summary['anomalous_ips'] = set()

# Start reporting thread
threading.Thread(target=report_summary, daemon=True).start()

# Start packet sniffing
sniff(iface=INTERFACE, prn=process_packet, store=False)
