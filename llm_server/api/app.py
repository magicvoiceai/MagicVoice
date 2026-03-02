from flask import Flask, jsonify, request, send_file
from flask_cors import CORS
import os
import sys

# Add parent directory to path to import services
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

app = Flask(__name__)
CORS(app)  # Enable CORS for all routes

# Import TTS service
try:
    from services.tts_service import get_tts_service
    tts_service = get_tts_service()
    TTS_AVAILABLE = True
except ImportError as e:
    print(f"Warning: TTS service not available: {e}")
    TTS_AVAILABLE = False

@app.route('/')
def home():
    return jsonify({"message": "Smart Serve LLM Service is running!"})

@app.route('/api/health', methods=['GET'])
def health_check():
    return jsonify({"status": "healthy", "service": "llm-service"})

@app.route('/api/predict', methods=['POST'])
def predict():
    """
    Example endpoint for LLM prediction
    """
    try:
        data = request.get_json()

        # Example: Process input and return dummy response
        input_text = data.get('input', '')

        # Here you would typically call your LLM model
        response = f"Processed: {input_text}"

        return jsonify({
            "success": True,
            "result": response
        })
    except Exception as e:
        return jsonify({
            "success": False,
            "error": str(e)
        }), 500


# ==================== TTS (Text-to-Speech) Endpoints ====================

@app.route('/api/tts/health', methods=['GET'])
def tts_health():
    """
    Check TTS service health and model status
    """
    if not TTS_AVAILABLE:
        return jsonify({
            "status": "unavailable",
            "service": "tts-service",
            "message": "TTS service not available"
        }), 503
    
    model_info = tts_service.get_model_info()
    return jsonify({
        "status": "healthy" if model_info["model_loaded"] else "model_not_loaded",
        "service": "tts-service",
        "model_info": model_info
    })


@app.route('/api/tts/generate', methods=['POST'])
def tts_generate():
    """
    Generate audio from text using few-shot learning
    
    Request Body:
        {
            "text": "Text to convert to speech",
            "reference_audio_path": "path/to/reference.wav",
            "reference_text": "Text corresponding to reference audio",
            "temperature": 0.7,  // optional
            "top_p": 0.9,        // optional
            "top_k": 50,         // optional
            "output_dir": "path/to/output"  // optional
        }
    
    Response:
        {
            "success": true/false,
            "audio_path": "path/to/generated.wav",
            "audio_data": [...],  // audio samples
            "sample": 24000,
            "message": "Status message"
        }
    """
    if not TTS_AVAILABLE:
        return jsonify({
            "success": False,
            "error": "TTS service not available"
        }), 503
    
    try:
        data = request.get_json()
        
        # Required parameters
        text = data.get('text', '')
        reference_audio_path = data.get('reference_audio_path', '')
        reference_text = data.get('reference_text', '')
        
        # Optional parameters
        temperature = data.get('temperature')
        top_p = data.get('top_p')
        top_k = data.get('top_k')
        output_dir = data.get('output_dir')
        
        # Validate required parameters
        if not text:
            return jsonify({
                "success": False,
                "error": "Missing required parameter: text"
            }), 400
        
        if not reference_audio_path:
            return jsonify({
                "success": False,
                "error": "Missing required parameter: reference_audio_path"
            }), 400
        
        if not reference_text:
            return jsonify({
                "success": False,
                "error": "Missing required parameter: reference_text"
            }), 400
        
        # Build kwargs for optional parameters
        kwargs = {}
        if temperature is not None:
            kwargs['temperature'] = temperature
        if top_p is not None:
            kwargs['top_p'] = top_p
        if top_k is not None:
            kwargs['top_k'] = top_k
        if output_dir is not None:
            kwargs['output_dir'] = output_dir
        
        # Generate audio
        result = tts_service.generate_audio(
            text=text,
            reference_audio_path=reference_audio_path,
            reference_text=reference_text,
            **kwargs
        )
        
        if result['success']:
            return jsonify(result)
        else:
            return jsonify(result), 500
            
    except Exception as e:
        return jsonify({
            "success": False,
            "error": str(e)
        }), 500


@app.route('/api/tts/batch-generate', methods=['POST'])
def tts_batch_generate():
    """
    Generate audio for multiple texts in batch
    
    Request Body:
        {
            "texts": ["Text 1", "Text 2", ...],
            "reference_audio_path": "path/to/reference.wav",
            "reference_text": "Text corresponding to reference audio",
            "temperature": 0.7,  // optional
            "top_p": 0.9,        // optional
            "top_k": 50,         // optional
            "output_dir": "path/to/output"  // optional
        }
    
    Response:
        [
            {
                "success": true/false,
                "audio_path": "path/to/generated.wav",
                ...
            },
            ...
        ]
    """
    if not TTS_AVAILABLE:
        return jsonify({
            "success": False,
            "error": "TTS service not available"
        }), 503
    
    try:
        data = request.get_json()
        
        # Required parameters
        texts = data.get('texts', [])
        reference_audio_path = data.get('reference_audio_path', '')
        reference_text = data.get('reference_text', '')
        
        # Validate required parameters
        if not texts or not isinstance(texts, list):
            return jsonify({
                "success": False,
                "error": "Missing or invalid parameter: texts (must be an array)"
            }), 400
        
        if not reference_audio_path:
            return jsonify({
                "success": False,
                "error": "Missing required parameter: reference_audio_path"
            }), 400
        
        if not reference_text:
            return jsonify({
                "success": False,
                "error": "Missing required parameter: reference_text"
            }), 400
        
        # Optional parameters
        kwargs = {}
        if 'temperature' in data:
            kwargs['temperature'] = data['temperature']
        if 'top_p' in data:
            kwargs['top_p'] = data['top_p']
        if 'top_k' in data:
            kwargs['top_k'] = data['top_k']
        if 'output_dir' in data:
            kwargs['output_dir'] = data['output_dir']
        
        # Generate audio in batch
        results = tts_service.batch_generate(
            texts=texts,
            reference_audio_path=reference_audio_path,
            reference_text=reference_text,
            **kwargs
        )
        
        return jsonify({
            "success": True,
            "results": results,
            "total": len(results),
            "successful": sum(1 for r in results if r['success']),
            "failed": sum(1 for r in results if not r['success'])
        })
        
    except Exception as e:
        return jsonify({
            "success": False,
            "error": str(e)
        }), 500


@app.route('/api/tts/audio/<path:filename>', methods=['GET'])
def tts_get_audio(filename):
    """
    Get generated audio file by filename
    
    Args:
        filename: Name of the audio file
    
    Returns:
        Audio file
    """
    if not TTS_AVAILABLE:
        return jsonify({
            "error": "TTS service not available"
        }), 503
    
    try:
        # Default output directory
        output_dir = request.args.get('output_dir', 'outputs/audio')
        file_path = os.path.join(output_dir, filename)
        
        if not os.path.exists(file_path):
            return jsonify({
                "error": f"Audio file not found: {filename}"
            }), 404
        
        return send_file(file_path, mimetype='audio/wav')
        
    except Exception as e:
        return jsonify({
            "error": str(e)
        }), 500


@app.route('/api/tts/model-info', methods=['GET'])
def tts_model_info():
    """
    Get information about the loaded TTS model
    
    Response:
        {
            "model_loaded": true/false,
            "model_path": "path/to/model",
            "device": "cuda/cpu",
            "config": {...},
            "service": "GPT-SoVITS TTS Service"
        }
    """
    if not TTS_AVAILABLE:
        return jsonify({
            "error": "TTS service not available"
        }), 503
    
    try:
        model_info = tts_service.get_model_info()
        return jsonify(model_info)
        
    except Exception as e:
        return jsonify({
            "error": str(e)
        }), 500

if __name__ == '__main__':
    port = int(os.environ.get('PORT', 5000))
    app.run(host='0.0.0.0', port=port, debug=True)