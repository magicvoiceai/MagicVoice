import re

def split_text(text, max_length=50):
    """
    Split text into segments of at most max_length characters, 
    respecting sentence boundaries.
    """
    if not text:
        return []
    
    # Remove potential BOM and zero-width spaces that might cause TTS issues
    text = text.replace('\ufeff', '').replace('\u200b', '')
    
    # Split by common sentence terminators while keeping them
    # This regex looks for sentence endings
    # Chinese and English punctuation
    segments = re.split(r'([。.!！?？\n;；])', text)
    
    result = []
    current_chunk = ""
    
    # Reassemble segments
    # re.split with capturing group returns [text, sep, text, sep, ...]
    
    temp_segments = []
    for i in range(0, len(segments) - 1, 2):
        temp_segments.append(segments[i] + segments[i+1])
    if len(segments) % 2 == 1:
        if segments[-1]:
            temp_segments.append(segments[-1])
            
    # print(f"Debug: temp_segments = {temp_segments}")

    for segment in temp_segments:
        segment = segment.strip()
        if not segment:
            continue
            
        if len(current_chunk) + len(segment) <= max_length:
            current_chunk += segment
        else:
            if current_chunk:
                result.append(current_chunk)
            current_chunk = segment
                
    if current_chunk:
        result.append(current_chunk)
        
    return result

# Test cases
cases = [
    ("你好。世界。", 20),
    ("你好。。世界。", 20),
    ("。你好", 20),
    ("你好\n世界", 20),
    ("你好\n\n世界", 20),
    ("你好；世界", 5),
    ("\ufeff你好。世界。", 20), # BOM at start
    ("你好\u200b世界", 20), # Zero width space
    ("   你好   ", 20), # Whitespace
    ("\n\n\n", 20), # Only newlines
]

for text, max_len in cases:
    print(f"Text: {repr(text)}, MaxLen: {max_len}")
    res = split_text(text, max_len)
    print(f"Result: {repr(res)}")
    print("-" * 20)
