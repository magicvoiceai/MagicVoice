"""
简化的Flask API - 可运行版本
提供TTS服务的HTTP接口
"""
from flask import Flask, request, jsonify, send_file
from flask_cors import CORS
import os
import sys
from pathlib import Path

# 添加项目根目录到Python路径
project_root = Path(__file__).parent.parent
sys.path.insert(0, str(project_root))

from services.tts_service_simple import get_tts_service

# 创建Flask应用
app = Flask(__name__)
CORS(app)  # 启用跨域支持

# 初始化TTS服务
tts_service = get_tts_service(device="cpu")

print("\n" + "=" * 60)
print("  GPT-SoVITS TTS API 服务")
print("=" * 60)
print("\n可用接口:")
print("  GET  /api/tts/health          - 健康检查")
print("  GET  /api/tts/model-info      - 获取模型信息")
print("  POST /api/tts/generate         - 生成音频")
print("  POST /api/tts/batch-generate   - 批量生成音频")
print("  GET  /api/tts/audio/<filename> - 下载音频文件")
print("=" * 60 + "\n")


@app.route('/api/health', methods=['GET'])
def health_check():
    """基础健康检查"""
    return jsonify({
        "status": "healthy",
        "service": "api-server"
    })


@app.route('/api/tts/health', methods=['GET'])
def tts_health_check():
    """TTS服务健康检查"""
    try:
        result = tts_service.health_check()
        return jsonify(result), 200
    except Exception as e:
        return jsonify({
            "status": "error",
            "message": str(e)
        }), 500


@app.route('/api/tts/model-info', methods=['GET'])
def model_info():
    """获取模型信息"""
    try:
        result = tts_service.get_model_info()
        return jsonify(result), 200
    except Exception as e:
        return jsonify({
            "error": str(e)
        }), 500


@app.route('/api/tts/generate', methods=['POST'])
def generate_audio():
    """生成音频"""
    try:
        # 获取请求数据
        data = request.get_json()
        
        # 验证必需参数
        if not data:
            return jsonify({
                "success": False,
                "message": "请求体不能为空"
            }), 400
        
        text = data.get('text')
        reference_audio_path = data.get('reference_audio_path')
        reference_text = data.get('reference_text')
        
        if not text:
            return jsonify({
                "success": False,
                "message": "参数 'text' 不能为空"
            }), 400
        
        if not reference_audio_path:
            return jsonify({
                "success": False,
                "message": "参数 'reference_audio_path' 不能为空"
            }), 400
        
        if not reference_text:
            return jsonify({
                "success": False,
                "message": "参数 'reference_text' 不能为空"
            }), 400
        
        # 获取可选参数
        temperature = data.get('temperature', 0.7)
        top_p = data.get('top_p', 0.9)
        top_k = data.get('top_k', 50)
        output_dir = data.get('output_dir', 'outputs/audio')
        
        # 调用服务生成音频
        result = tts_service.generate_audio(
            text=text,
            reference_audio_path=reference_audio_path,
            reference_text=reference_text,
            temperature=temperature,
            top_p=top_p,
            top_k=top_k,
            output_dir=output_dir
        )
        
        if result['success']:
            return jsonify(result), 200
        else:
            return jsonify(result), 400
            
    except Exception as e:
        return jsonify({
            "success": False,
            "message": f"服务器错误: {str(e)}"
        }), 500


@app.route('/api/tts/batch-generate', methods=['POST'])
def batch_generate():
    """批量生成音频"""
    try:
        # 获取请求数据
        data = request.get_json()
        
        # 验证必需参数
        if not data:
            return jsonify({
                "success": False,
                "message": "请求体不能为空"
            }), 400
        
        texts = data.get('texts')
        reference_audio_path = data.get('reference_audio_path')
        reference_text = data.get('reference_text')
        
        if not texts or not isinstance(texts, list):
            return jsonify({
                "success": False,
                "message": "参数 'texts' 必须是一个非空列表"
            }), 400
        
        if not reference_audio_path:
            return jsonify({
                "success": False,
                "message": "参数 'reference_audio_path' 不能为空"
            }), 400
        
        if not reference_text:
            return jsonify({
                "success": False,
                "message": "参数 'reference_text' 不能为空"
            }), 400
        
        # 获取可选参数
        temperature = data.get('temperature', 0.7)
        top_p = data.get('top_p', 0.9)
        top_k = data.get('top_k', 50)
        output_dir = data.get('output_dir', 'outputs/audio')
        
        # 调用服务批量生成音频
        results = tts_service.batch_generate(
            texts=texts,
            reference_audio_path=reference_audio_path,
            reference_text=reference_text,
            temperature=temperature,
            top_p=top_p,
            top_k=top_k,
            output_dir=output_dir
        )
        
        # 统计结果
        total = len(results)
        successful = sum(1 for r in results if r.get('success'))
        failed = total - successful
        
        return jsonify({
            "success": successful > 0,
            "results": results,
            "total": total,
            "successful": successful,
            "failed": failed
        }), 200
        
    except Exception as e:
        return jsonify({
            "success": False,
            "message": f"服务器错误: {str(e)}"
        }), 500


@app.route('/api/tts/audio/<filename>', methods=['GET'])
def get_audio(filename):
    """下载音频文件"""
    try:
        # 获取输出目录
        output_dir = request.args.get('output_dir', 'outputs/audio')
        
        # 构建文件路径
        filepath = os.path.join(output_dir, filename)
        
        # 检查文件是否存在
        if not os.path.exists(filepath):
            return jsonify({
                "error": "文件不存在",
                "filename": filename
            }), 404
        
        # 检查是否是文件
        if not os.path.isfile(filepath):
            return jsonify({
                "error": "不是有效的文件",
                "filename": filename
            }), 400
        
        # 发送文件
        return send_file(
            filepath,
            mimetype='audio/wav',
            as_attachment=True,
            download_name=filename
        )
        
    except Exception as e:
        return jsonify({
            "error": f"服务器错误: {str(e)}"
        }), 500


@app.errorhandler(404)
def not_found(error):
    """404错误处理"""
    return jsonify({
        "error": "接口不存在",
        "message": "请检查API路径"
    }), 404


@app.errorhandler(500)
def internal_error(error):
    """500错误处理"""
    return jsonify({
        "error": "内部服务器错误",
        "message": str(error)
    }), 500


if __name__ == '__main__':
    print("\n🚀 启动服务中...")
    print("📍 服务地址: http://localhost:5000")
    print("📖 查看文档: docs/TTS_USAGE.md")
    print("\n按 Ctrl+C 停止服务\n")
    
    app.run(
        host='0.0.0.0',
        port=5000,
        debug=True,
        threaded=True
    )