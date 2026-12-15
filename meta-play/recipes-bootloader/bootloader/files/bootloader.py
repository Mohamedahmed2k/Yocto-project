import serial
import struct
import os
import sys
import glob
from time import sleep
import traceback
from Crypto.Cipher import AES
from Crypto.Util.Padding import pad, unpad


from Crypto.Random import get_random_bytes

''' Bootloader Commands '''
CBL_JUMP_APP_CMD             = 0x14
CBL_FLASH_ERASE_CMD          = 0x15
CBL_MEM_WRITE_CMD            = 0x16
CBL_ED_W_PROTECT_CMD         = 0x17
CBL_MEM_READ_CMD             = 0x18
CBL_READ_SECTOR_STATUS_CMD   = 0x19

CBL_SET_KEY_CMD              = 0x22

INVALID_SECTOR_NUMBER        = 0x00
VALID_SECTOR_NUMBER          = 0x01
UNSUCCESSFUL_ERASE           = 0x02
SUCCESSFUL_ERASE             = 0x03

FLASH_PAYLOAD_WRITE_FAILED   = 0x00
FLASH_PAYLOAD_WRITE_PASSED   = 0x01

verbose_mode = 1
Memory_Write_Active = 0
key = bytes([
    0x2b, 0x7e, 0x15, 0x16,
    0x28, 0xae, 0xd2, 0xa6,
    0xab, 0xf7, 0x15, 0x88,
    0x09, 0xcf, 0x4f, 0x3c
])



new_key = get_random_bytes(16)

def send_encrypted_key_to_bootloader():
    """Generate a random key, encrypt it with default key, and send to bootloader"""
    global Serial_Port_Obj


    # Encrypt the key with default key
    cipher = AES.new(key, AES.MODE_ECB)
    encrypted_key = cipher.encrypt(pad(new_key, AES.block_size))

    # Prepare command packet
    CBL_SET_KEY_CMD = 0x22  # New command code for setting key
    BL_Host_Buffer = [0] * 32
    BL_Host_Buffer[0] = 21  # Packet length (1 + 1 + 16 + 4 - 1)
    BL_Host_Buffer[1] = CBL_SET_KEY_CMD
    BL_Host_Buffer[2:18] = encrypted_key

    # Calculate CRC
    CRC32_Value = Calculate_CRC32(BL_Host_Buffer, 18)
    BL_Host_Buffer[18] = Word_Value_To_Byte_Value(CRC32_Value, 1, 1)
    BL_Host_Buffer[19] = Word_Value_To_Byte_Value(CRC32_Value, 2, 1)
    BL_Host_Buffer[20] = Word_Value_To_Byte_Value(CRC32_Value, 3, 1)
    BL_Host_Buffer[21] = Word_Value_To_Byte_Value(CRC32_Value, 4, 1)

    # Send packet
    Write_Data_To_Serial_Port(BL_Host_Buffer[0], 1)
    for Data in BL_Host_Buffer[1:22]:
        Write_Data_To_Serial_Port(Data, 1)

    # Wait for response
    return Read_Data_From_Serial_Port(CBL_SET_KEY_CMD)



def encrypt_firmware(input_file, output_file, key):
    """Encrypt firmware using AES-128-ECB """

    # Create cipher object
    cipher = AES.new(key, AES.MODE_ECB)

    # Read input file
    with open(input_file, 'rb') as f:
        plaintext = f.read()

    # Check length of plaintext
    if len(plaintext) == 0:
        raise ValueError("Input file is empty.")

    # Pad and encrypt data
    padded_plaintext = pad(plaintext, AES.block_size)
    ciphertext = cipher.encrypt(padded_plaintext)

    # Write ciphertext to output file
    with open(output_file, 'wb') as f:
        f.write(ciphertext)

    print(f"Firmware encrypted successfully to {output_file}")
    print(f"Key (hex): {key.hex()}")
    print(f"Plaintext length: {len(plaintext)} bytes")
    print(f"Padded plaintext length: {len(padded_plaintext)} bytes")
def Check_Serial_Ports():
    Serial_Ports = []

    if sys.platform.startswith('win'):
        Ports = ['COM%s' % (i + 1) for i in range(256)]
    else:
        raise EnvironmentError("Error !! Unsupported Platform \n")

    for Serial_Port in Ports:
        try:
            test = serial.Serial(Serial_Port)
            test.close()
            Serial_Ports.append(Serial_Port)
        except (OSError, serial.SerialException):
            pass

    return Serial_Ports

def Check_Serial_Ports():
    Serial_Ports = []

    if sys.platform.startswith('win'):
        Ports = ['COM%s' % (i + 1) for i in range(256)]
    elif sys.platform.startswith('linux') or sys.platform.startswith('darwin'):
        Ports = glob.glob('/dev/tty[A-Za-z]*')
    else:
        raise EnvironmentError("Error !! Unsupported Platform \n")

    for Serial_Port in Ports:
        try:
            if sys.platform.startswith('linux') or sys.platform.startswith('darwin'):
                if 'Bluetooth' in Serial_Port or 'ttyS' in Serial_Port:
                    continue
            test = serial.Serial(Serial_Port)
            test.close()
            Serial_Ports.append(Serial_Port)
        except (OSError, serial.SerialException):
            pass

    return Serial_Ports

def Serial_Port_Configuration(Port_Number):
    global Serial_Port_Obj
    try:
        if sys.platform.startswith('linux') or sys.platform.startswith('darwin'):
            # On Linux, you might need to adjust permissions or use sudo
            print(f"Attempting to open {Port_Number} - you may need sudo privileges")
        Serial_Port_Obj = serial.Serial(Port_Number, 115200, timeout=2)
    except Exception as e:
        print("\nError !! Could not open port")
        print(f"Error details: {str(e)}")
        print(traceback.format_exc())

        Port_Number = Check_Serial_Ports()
        if not Port_Number:
            print("\nError !! No ports Detected")
        else:
            print("\nHere are some available ports on your system. Try Again !!")
            print("\n   ", Port_Number)
        return -1

    if Serial_Port_Obj.is_open:
        print("Port Open Success \n")
    else:
        print("Port Open Failed \n")

def Write_Data_To_Serial_Port(Value, Length):
    _data = struct.pack('>B', Value)
    if(verbose_mode):
        Value = bytearray(_data)
        print("   "+"0x{:02x}".format(Value[0]), end = ' ')
        if(Memory_Write_Active and (not verbose_mode)):
            print("#", end = ' ')
        Serial_Port_Obj.write(_data)

def Read_Serial_Port(Data_Len):

    Serial_Value = Serial_Port_Obj.read(Data_Len)
    Serial_Value_len = len(Serial_Value)
    while Serial_Value_len <= 0:
        Serial_Value = Serial_Port_Obj.read(Data_Len)
        Serial_Value_len = len(Serial_Value)
        print("Waiting Replay from the Bootloader")
    return Serial_Value

    '''
    Serial_Value = Serial_Port_Obj.read(Data_Len)
    return Serial_Value
    '''

def Read_Data_From_Serial_Port(Command_Code):
    Length_To_Follow = 0

    BL_ACK = Read_Serial_Port(2)
    if(len(BL_ACK)):
        BL_ACK_Array = bytearray(BL_ACK)
        if(BL_ACK_Array[0] == 0xCD):
            print ("\n   Received Acknowledgement from Bootloader")
            Length_To_Follow = BL_ACK_Array[1]
            print("   Preparing to receive (", int(Length_To_Follow), ") bytes from the bootloader")
            if(Command_Code == CBL_JUMP_APP_CMD ):
                Process_CBL_JUMP_APP_CMD(Length_To_Follow)
            elif (Command_Code == CBL_FLASH_ERASE_CMD):
                Process_CBL_FLASH_ERASE_CMD(Length_To_Follow)
            elif (Command_Code == CBL_MEM_WRITE_CMD):
                Process_CBL_MEM_WRITE_CMD(Length_To_Follow)
            elif (Command_Code == CBL_SET_KEY_CMD ):
                Process_CBL_SET_KEY_CMD (Length_To_Follow)

        else:
            print ("\n   Received Not-Acknowledgement from Bootloader")
            sys.exit()

def Process_CBL_JUMP_APP_CMD(Data_Len):
    Serial_Data = Read_Serial_Port(Data_Len)
    value = bytearray(Serial_Data)
    if(value[0] == 1):

        print("\n   Address Status is Valid")
    else:
        print("value=",value[0])
        print("\n   Address Status is InValid")

def Process_CBL_FLASH_ERASE_CMD(Data_Len):
    BL_Erase_Status = 0
    Serial_Data = Read_Serial_Port(Data_Len)
    if(len(Serial_Data)):
        BL_Erase_Status = bytearray(Serial_Data)
        if(BL_Erase_Status[0] == INVALID_SECTOR_NUMBER):
            print("\n   Erase Status -> Invalid Sector Number ")
        elif (BL_Erase_Status[0] == UNSUCCESSFUL_ERASE):
            print("\n   Erase Status -> Unsuccessfule Erase ")
        elif (BL_Erase_Status[0] == SUCCESSFUL_ERASE):
            print("\n   Erase Status -> Successfule Erase ")
        else:
            print("\n   Erase Status -> Unknown Error")
    else:
        print("Timeout !!, Bootloader is not responding")

def Process_CBL_MEM_WRITE_CMD(Data_Len):
    global Memory_Write_All
    BL_Write_Status = 0
    Serial_Data = Read_Serial_Port(Data_Len)
    BL_Write_Status = bytearray(Serial_Data)
    if(BL_Write_Status[0] == FLASH_PAYLOAD_WRITE_FAILED):
        print("\n   Write Status -> Write Failed or Invalid Address ")
    elif (BL_Write_Status[0] == FLASH_PAYLOAD_WRITE_PASSED):
        print("\n   Write Status -> Write Successfule ")
        Memory_Write_All = Memory_Write_All and FLASH_PAYLOAD_WRITE_PASSED
    else:
        print("Timeout !!, Bootloader is not responding")


def Process_CBL_SET_KEY_CMD(Data_Len):
    Serial_Data = Read_Serial_Port(Data_Len)
    value = bytearray(Serial_Data)
    print("value= ",value[0])
    if value[0]:
            print("\n   Key successfully sent and set in bootloader")
    else:
            print("\n   Failed to set key in bootloader")


def Calculate_CRC32(Buffer, Buffer_Length):
    CRC_Value = 0xFFFFFFFF
    for DataElem in Buffer[0:Buffer_Length]:
        CRC_Value = CRC_Value ^ DataElem
        for DataElemBitLen in range(32):
            if(CRC_Value & 0x80000000):
                CRC_Value = (CRC_Value << 1) ^ 0x04C11DB7
            else:
                CRC_Value = (CRC_Value << 1)
    return CRC_Value

def Word_Value_To_Byte_Value(Word_Value, Byte_Index, Byte_Lower_First):
    Byte_Value = (Word_Value >> (8 * (Byte_Index - 1)) & 0x000000FF)
    return Byte_Value

def Word_Value_To_Halfword_Value(Word_Value, Halfword_Index, Halfword_Lower_First):
    shift_bits = 16 * (Halfword_Index - 1) if Halfword_Lower_First else 16 * (2 - Halfword_Index)
    Halfword_Value = (Word_Value >> shift_bits) & 0x0000FFFF
    return Halfword_Value

def CalulateBinFileLength():
    BinFileLength = os.path.getsize("sec_encrypted.bin")
    return BinFileLength

def OpenBinFile():
    global BinFile
    BinFile = open('sec_encrypted.bin', 'rb')

def Decode_CBL_Command(Command):
    BL_Host_Buffer = []
    BL_Return_Value = 0

    ''' Clear the bootloader host buffer '''
    for counter in range(255):
        BL_Host_Buffer.append(0)

    if (Command == 16):
        print("Jump bootloader to specified address command")
        CBL_JUMP_APP_CMD_Len = 10
        CBL_Jump_Address = 0x8008000

        BL_Host_Buffer[0] =  CBL_JUMP_APP_CMD_Len - 1
        BL_Host_Buffer[1] = CBL_JUMP_APP_CMD
        BL_Host_Buffer[2] = Word_Value_To_Byte_Value(CBL_Jump_Address, 1, 1)
        BL_Host_Buffer[3] = Word_Value_To_Byte_Value(CBL_Jump_Address, 2, 1)
        BL_Host_Buffer[4] = Word_Value_To_Byte_Value(CBL_Jump_Address, 3, 1)
        BL_Host_Buffer[5] = Word_Value_To_Byte_Value(CBL_Jump_Address, 4, 1)
        CRC32_Value = Calculate_CRC32(BL_Host_Buffer,  CBL_JUMP_APP_CMD_Len - 4)
        CRC32_Value = CRC32_Value & 0xFFFFFFFF
        BL_Host_Buffer[6] = Word_Value_To_Byte_Value(CRC32_Value, 1, 1)
        BL_Host_Buffer[7] = Word_Value_To_Byte_Value(CRC32_Value, 2, 1)
        BL_Host_Buffer[8] = Word_Value_To_Byte_Value(CRC32_Value, 3, 1)
        BL_Host_Buffer[9] = Word_Value_To_Byte_Value(CRC32_Value, 4, 1)
        Write_Data_To_Serial_Port(BL_Host_Buffer[0], 1)
        for Data in BL_Host_Buffer[1 :  CBL_JUMP_APP_CMD_Len]:
            Write_Data_To_Serial_Port(Data,  CBL_JUMP_APP_CMD_Len - 1)
        Read_Data_From_Serial_Port(CBL_JUMP_APP_CMD)
    elif (Command == 14):
        print("Mass erase or sector erase of the user flash command")
        CBL_FLASH_ERASE_CMD_Len = 11
        SectorNumber = 0
        NumberOfSectors = 0
        BL_Host_Buffer[0] = CBL_FLASH_ERASE_CMD_Len - 1
        BL_Host_Buffer[1] = CBL_FLASH_ERASE_CMD
        SectorNumber = 0xff

        if(SectorNumber != 0xFF):
            NumberOfSectors = int(input("\n   Please enter number of pages to erase (96 Max): "), 16)
        BL_Host_Buffer[2] = Word_Value_To_Byte_Value(SectorNumber, 1, 1)
        BL_Host_Buffer[3] = Word_Value_To_Byte_Value(SectorNumber, 2, 1)
        BL_Host_Buffer[4] = Word_Value_To_Byte_Value(SectorNumber, 3, 1)
        BL_Host_Buffer[5] = Word_Value_To_Byte_Value(SectorNumber, 4, 1)

        BL_Host_Buffer[6] = NumberOfSectors
        CRC32_Value = Calculate_CRC32(BL_Host_Buffer, CBL_FLASH_ERASE_CMD_Len - 4)
        CRC32_Value = CRC32_Value & 0xFFFFFFFF
        BL_Host_Buffer[7] = Word_Value_To_Byte_Value(CRC32_Value, 1, 1)
        BL_Host_Buffer[8] = Word_Value_To_Byte_Value(CRC32_Value, 2, 1)
        BL_Host_Buffer[9] = Word_Value_To_Byte_Value(CRC32_Value, 3, 1)
        BL_Host_Buffer[10] = Word_Value_To_Byte_Value(CRC32_Value, 4, 1)
        Write_Data_To_Serial_Port(BL_Host_Buffer[0], 1)
        for Data in BL_Host_Buffer[1 : CBL_FLASH_ERASE_CMD_Len]:
            Write_Data_To_Serial_Port(Data, CBL_FLASH_ERASE_CMD_Len - 1)
        Read_Data_From_Serial_Port(CBL_FLASH_ERASE_CMD)
    elif (Command == 15):
        print("Write data into different memories of the MCU command")
        global Memory_Write_Is_Active
        global Memory_Write_All
        File_Total_Len = 0
        BinFileRemainingBytes = 0
        BinFileSentBytes = 0
        BaseMemoryAddress = 0
        BinFileReadLength = 0
        Memory_Write_All = 1

        ''' Get the total length of the binary file '''
        File_Total_Len = CalulateBinFileLength()
        print("   Preparing writing a binary file with length (", File_Total_Len, ") Bytes")
        ''' Open the binary file '''
        OpenBinFile()
        ''' Calculate the remaining payload '''
        BinFileRemainingBytes = File_Total_Len - BinFileSentBytes
        ''' Get the start address to write the payload '''
        BaseMemoryAddress = 0x8008000

        ''' Keep sending the write packet till the last payload byte '''
        while(BinFileRemainingBytes):
            ''' Memory write is active '''
            Memory_Write_Is_Active = 1

            ''' Read 128 bytes from the binary file each time '''
            if(BinFileRemainingBytes >= 64):
                BinFileReadLength = 64
            else:
                BinFileReadLength = BinFileRemainingBytes

            for BinFileByte in range(BinFileReadLength):
                BinFileByteValue = BinFile.read(1)
                BinFileByteValue = bytearray(BinFileByteValue)
                BL_Host_Buffer[7 + BinFileByte] = int(BinFileByteValue[0])

            ''' Update the Host packet with the command code ID '''
            BL_Host_Buffer[1] = CBL_MEM_WRITE_CMD

            ''' Update the Host packet with the base address '''
            BL_Host_Buffer[2] = Word_Value_To_Byte_Value(BaseMemoryAddress, 1, 1)
            BL_Host_Buffer[3] = Word_Value_To_Byte_Value(BaseMemoryAddress, 2, 1)
            BL_Host_Buffer[4] = Word_Value_To_Byte_Value(BaseMemoryAddress, 3, 1)
            BL_Host_Buffer[5] = Word_Value_To_Byte_Value(BaseMemoryAddress, 4, 1)

            ''' Update the Host packet with the payload length '''
            BL_Host_Buffer[6] = BinFileReadLength

            ''' Update the Host packet with the packet length '''
            CBL_MEM_WRITE_CMD_Len = (BinFileReadLength + 11)
            BL_Host_Buffer[0] = CBL_MEM_WRITE_CMD_Len - 1

            ''' Update the Host packet with the calculated CRC32 '''
            CRC32_Value = Calculate_CRC32(BL_Host_Buffer, CBL_MEM_WRITE_CMD_Len - 4)
            CRC32_Value = CRC32_Value & 0xFFFFFFFF
            print(CRC32_Value)
            BL_Host_Buffer[7 + BinFileReadLength] = Word_Value_To_Byte_Value(CRC32_Value, 1, 1)
            BL_Host_Buffer[8 + BinFileReadLength] = Word_Value_To_Byte_Value(CRC32_Value, 2, 1)
            BL_Host_Buffer[9 + BinFileReadLength] = Word_Value_To_Byte_Value(CRC32_Value, 3, 1)
            BL_Host_Buffer[10+ BinFileReadLength] = Word_Value_To_Byte_Value(CRC32_Value, 4, 1)

            ''' Calculate the next Base memory address '''
            BaseMemoryAddress = BaseMemoryAddress + BinFileReadLength

            ''' Send the packet length to the bootloader '''
            Write_Data_To_Serial_Port(BL_Host_Buffer[0], 1)

            sleep(.1)
            #print("code:")
            ''' Send the complete packet to the bootloader '''
            for Data in BL_Host_Buffer[1 : CBL_MEM_WRITE_CMD_Len]:
                Write_Data_To_Serial_Port(Data, CBL_MEM_WRITE_CMD_Len - 1)

            ''' Update the total number of bytes sent to the bootloader '''
            BinFileSentBytes = BinFileSentBytes + BinFileReadLength

            ''' Calculate the remaining payload '''
            BinFileRemainingBytes = File_Total_Len - BinFileSentBytes
            print("\n   Bytes sent to the bootloader :{0}".format(BinFileSentBytes))

            ''' Read the response from the bootloader '''
            BL_Return_Value = Read_Data_From_Serial_Port(CBL_MEM_WRITE_CMD)
            sleep(0.1)
        ''' Memory write is inactive '''
        Memory_Write_Is_Active = 0
        if(Memory_Write_All == 1):
            print("\n\n Payload Written Successfully")


    elif (Command == 13):
        print("Send encrypted key to bootloader")
        send_encrypted_key_to_bootloader()




if __name__ == "__main__":
    if len(sys.argv) == 3:
        binary_input_file = sys.argv[1]
        serial_port_name = sys.argv[2]

        # Encrypt firmware
        encrypt_firmware(binary_input_file, "sec_encrypted.bin", new_key)

        # Connect to serial
        Serial_Port_Configuration(serial_port_name)

        # Automatically run flash erase and memory write
        print("\n⚙️ Binary file detected. Running auto bootloader commands...")
        Decode_CBL_Command(13)
        Decode_CBL_Command(14)  # Flash Erase

        Decode_CBL_Command(15)  # Memory Write
        Decode_CBL_Command(16)


    elif len(sys.argv) == 2:
        serial_port_name = sys.argv[1]

        # Connect to serial
        Serial_Port_Configuration(serial_port_name)

    else:
        print("❌ Usage:")
        print("   python3 bootloader.py <binary_file> <serial_port>  # Auto mode")
        print("   OR")
        print("   python3 bootloader.py <serial_port>                # Manual mode")
        sys.exit(1)
