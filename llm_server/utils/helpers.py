"""
Utility functions for the LLM service
"""
import logging
import json
from datetime import datetime

def setup_logger(name, level=logging.INFO):
    """Setup logger for the application"""
    formatter = logging.Formatter('%(asctime)s %(levelname)s %(name)s %(message)s')

    handler = logging.StreamHandler()
    handler.setFormatter(formatter)

    logger = logging.getLogger(name)
    logger.setLevel(level)
    logger.addHandler(handler)

    return logger

def format_response(success, data=None, error=None):
    """Format standardized API response"""
    response = {
        "success": success,
        "timestamp": datetime.utcnow().isoformat(),
        "data": data
    }

    if error:
        response["error"] = error

    return response

def validate_input(data, required_fields):
    """Validate required fields in input data"""
    missing_fields = []
    for field in required_fields:
        if field not in data or data[field] is None or data[field] == "":
            missing_fields.append(field)

    if missing_fields:
        return False, f"Missing required fields: {', '.join(missing_fields)}"

    return True, None