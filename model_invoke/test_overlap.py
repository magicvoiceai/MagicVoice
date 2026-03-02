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
text = "这是一个测试文本。它包含多个句子，我们希望看到它们被分割后是否会有重叠。如果一切正常，应该没有重复的字词。"
segments = split_text(text, max_length=15) # Small max_length to force splits

print(f"Original Text ({len(text)} chars): {text}")
print(f"Segments: {segments}")

reconstructed = "".join(segments)
print(f"Reconstructed ({len(reconstructed)} chars): {reconstructed}")

if text == reconstructed:
    print("SUCCESS: No overlap or missing content.")
else:
    print("FAILURE: Content mismatch!")
    # Simple diff check
    import difflib
    for diff in difflib.ndiff(text, reconstructed):
        if diff[0] != ' ':
            print(diff)
