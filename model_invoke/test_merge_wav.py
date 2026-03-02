import wave
import os
import tempfile
import struct
from main import merge_wav_files

def create_test_wav(filename, duration=0.1, freq=440.0):
    with wave.open(filename, 'w') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(44100)
        
        n_frames = int(duration * 44100)
        data = b''
        for i in range(n_frames):
            value = int(32767.0 * 0.5 * (i % 100) / 100.0) # Simple sawtooth
            data += struct.pack('<h', value)
            
        w.writeframes(data)

def test_merge():
    # Create temp files
    with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as f1:
        path1 = f1.name
    with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as f2:
        path2 = f2.name
    with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as f_out:
        output_path = f_out.name
        
    try:
        # Create test audio
        create_test_wav(path1)
        create_test_wav(path2)
        
        print(f"Created test files: {path1}, {path2}")
        
        # Test merge
        result = merge_wav_files([path1, path2], output_path)
        
        if result and os.path.exists(output_path):
            size = os.path.getsize(output_path)
            print(f"Merge successful. Output file size: {size} bytes")
            
            with wave.open(output_path, 'rb') as w:
                print(f"Output frames: {w.getnframes()}")
                # 0.1s + 0.05s silence + 0.1s = 0.25s
                # 0.25 * 44100 = 11025 frames
                expected_frames = int((0.1 + 0.05 + 0.1) * 44100)
                print(f"Expected frames (approx): {expected_frames}")
                
        else:
            print("Merge failed or output file not found.")
            
    finally:
        # Cleanup
        if os.path.exists(path1): os.unlink(path1)
        if os.path.exists(path2): os.unlink(path2)
        if os.path.exists(output_path): os.unlink(output_path)

if __name__ == "__main__":
    test_merge()
