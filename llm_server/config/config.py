import os
from dotenv import load_dotenv

load_dotenv()

class Config:
    # LLM Configuration
    LLM_MODEL_NAME = os.getenv('LLM_MODEL_NAME', 'gpt2')
    LLM_MAX_LENGTH = int(os.getenv('LLM_MAX_LENGTH', '100'))
    LLM_TEMPERATURE = float(os.getenv('LLM_TEMPERATURE', '0.7'))

    # API Configuration
    API_HOST = os.getenv('API_HOST', '0.0.0.0')
    API_PORT = int(os.getenv('API_PORT', '5000'))

    # Service Configuration
    DEBUG = os.getenv('DEBUG', 'False').lower() == 'true'

    # Paths
    MODEL_PATH = os.getenv('MODEL_PATH', './models')
    DATA_PATH = os.getenv('DATA_PATH', './data')