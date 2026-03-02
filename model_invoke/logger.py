import logging
import os
from datetime import datetime
from logging.handlers import TimedRotatingFileHandler
from pathlib import Path

class ColoredFormatter(logging.Formatter):
    """带颜色的日志格式化器（仅用于控制台）"""
    
    COLORS = {
        'DEBUG': '\033[36m',      # 青色
        'INFO': '\033[32m',       # 绿色
        'WARNING': '\033[33m',    # 黄色
        'ERROR': '\033[31m',      # 红色
        'CRITICAL': '\033[35m',   # 紫色
    }
    RESET = '\033[0m'
    
    def format(self, record):
        # 添加颜色
        levelname = record.levelname
        if levelname in self.COLORS:
            record.levelname = f"{self.COLORS[levelname]}{levelname}{self.RESET}"
        return super().format(record)

def setup_logger(name='app', log_dir='logs', level=logging.INFO):
    """
    设置并返回日志记录器
    
    Args:
        name: 日志记录器名称
        log_dir: 日志目录
        level: 日志级别
        
    Returns:
        logging.Logger: 配置好的日志记录器
    """
    # 创建日志目录
    log_path = Path(log_dir)
    log_path.mkdir(exist_ok=True)
    
    # 获取当前日期
    today = datetime.now().strftime('%Y-%m-%d')
    
    # 创建日志记录器
    logger = logging.getLogger(name)
    logger.setLevel(level)
    
    # 避免重复添加处理器
    if logger.handlers:
        return logger
    
    # 日志格式
    detailed_format = '[%(asctime)s] [%(levelname)s] [%(name)s] %(message)s'
    date_format = '%Y-%m-%d %H:%M:%S'
    
    # 1. 控制台处理器（带颜色）
    console_handler = logging.StreamHandler()
    console_handler.setLevel(level)
    console_formatter = ColoredFormatter(detailed_format, datefmt=date_format)
    console_handler.setFormatter(console_formatter)
    logger.addHandler(console_handler)
    
    # 2. 普通日志文件处理器（按天轮转，保留7天）
    info_file = log_path / f'{name}_{today}.log'
    file_handler = TimedRotatingFileHandler(
        filename=str(info_file),
        when='midnight',
        interval=1,
        backupCount=7,
        encoding='utf-8'
    )
    file_handler.setLevel(level)
    file_formatter = logging.Formatter(detailed_format, datefmt=date_format)
    file_handler.setFormatter(file_formatter)
    logger.addHandler(file_handler)
    
    # 3. 错误日志文件处理器（只记录ERROR及以上级别）
    error_file = log_path / f'{name}_error_{today}.log'
    error_handler = TimedRotatingFileHandler(
        filename=str(error_file),
        when='midnight',
        interval=1,
        backupCount=30,  # 错误日志保留30天
        encoding='utf-8'
    )
    error_handler.setLevel(logging.ERROR)
    error_formatter = logging.Formatter(detailed_format, datefmt=date_format)
    error_handler.setFormatter(error_formatter)
    logger.addHandler(error_handler)
    
    return logger

def get_logger(name):
    """
    获取或创建指定名称的日志记录器
    
    Args:
        name: 日志记录器名称（通常使用模块名）
        
    Returns:
        logging.Logger: 日志记录器
    """
    return logging.getLogger(name)

# 配置根日志记录器
root_logger = setup_logger('app', log_dir='logs')

# 为不同模块创建便捷的日志记录器
main_logger = get_logger('app.main')
api_logger = get_logger('app.api')
voice_design_logger = get_logger('app.voice_design')
voice_clone_logger = get_logger('app.voice_clone')
custom_voice_logger = get_logger('app.custom_voice')
seedvc_logger = get_logger('app.seedvc')
