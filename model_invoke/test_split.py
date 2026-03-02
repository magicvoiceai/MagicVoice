import re

def split_text(text, max_length=50):
    """
    Split text into segments.
    1. Prefer splitting at punctuation and whitespace: [,，。.!！?？:：;；、\s]
    2. Try to keep segment length <= max_length.
    3. If a segment without punctuation exceeds 1.2 * max_length, force split it.
    """
    if not text:
        return []
    
    # 1. Split by extended punctuation including whitespace
    # Using capturing group to keep the separator
    segments = re.split(r'([,，。.!！?？:：;；、\s])', text)
    
    # Reassemble [text, sep, text, sep...] into [text+sep, text+sep...]
    temp_segments = []
    for i in range(0, len(segments) - 1, 2):
        temp_segments.append(segments[i] + segments[i+1])
    if len(segments) % 2 == 1:
        if segments[-1]:
            temp_segments.append(segments[-1])
            
    # print(f"Debug: temp_segments = {temp_segments}")

    result = []
    current_chunk = ""
    
    limit_length = int(max_length * 1.2)

    for segment in temp_segments:
        # Check if the individual segment is extremely long
        if len(segment) > limit_length:
            # If current_chunk has content, save it first
            if current_chunk:
                result.append(current_chunk)
                current_chunk = ""
            
            # Force split the long segment
            # We split it into chunks of max_length
            for i in range(0, len(segment), max_length):
                chunk = segment[i:i + max_length]
                if len(chunk) > 0:
                     # Check if this chunk can be a start of new current_chunk or just added to result
                     # Since it came from a very long segment, we likely just add it to result
                     # But the last piece might be short, so we could set it as current_chunk?
                     # To be safe and simple: just add fully filled chunks to result, 
                     # and if the last one is short, maybe keep it?
                     # Let's just treat them as independent chunks for now to ensure they are split.
                     if len(chunk) == max_length:
                         result.append(chunk)
                     else:
                         # Last piece, set as current_chunk for next iteration
                         current_chunk = chunk
            continue

        # Normal merge logic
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
    ("产品展示一 社会上习惯于把科学和技术连在一起,统称为··· 查看详情 关于我们 公司自20年成立 自主研发NaN+ MAGIC VOICE魔音,这家源自中国的汽车音响品牌,近年来在国际市场上崭露头角,已成功进军美国、泰国等多个国家,并拥", 50),
    ("这是一段非常非常长的文字没有任何标点符号或者是空格它应该被强制分割因为它超过了限制长度的百分之二十所以我们要测试一下这个功能是否正常工作", 10),
]

for text, max_len in cases:
    print(f"Text: '{text}', MaxLen: {max_len}")
    res = split_text(text, max_len)
    print(f"Result: {res}")
    for r in res:
        print(f"  - '{r}' (len: {len(r)})")
    print("-" * 50)
 