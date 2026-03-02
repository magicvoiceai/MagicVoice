package com.smart.serve.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.info.MultimediaInfo;

import java.io.File;

public class AudioUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(AudioUtil.class);

    /**
     * 获取音频文件时长（秒）
     * @param file 音频文件
     * @return 时长（秒），如果获取失败返回 0
     */
    public static int getDurationSeconds(File file) {
        if (file == null || !file.exists()) {
            return 0;
        }
        try {
            MultimediaObject instance = new MultimediaObject(file);
            MultimediaInfo result = instance.getInfo();
            long durationMs = result.getDuration();
            return (int) Math.ceil(durationMs / 1000.0);
        } catch (Exception e) {
            LOGGER.error("Failed to calculate audio duration for file: {}", file.getAbsolutePath(), e);
        }
        return 0;
    }
}
