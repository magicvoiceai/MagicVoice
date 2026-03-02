package com.smart.serve.mapper;

import com.smart.serve.entity.VoiceModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoiceModelMapper {
    int insert(VoiceModel voiceModel);

    VoiceModel selectById(@Param("id") Long id);

    List<VoiceModel> selectByUserId(@Param("userId") Long userId, 
                                    @Param("isPublic") Boolean isPublic,
                                    @Param("offset") int offset, 
                                    @Param("limit") int limit);

    int countByUserId(@Param("userId") Long userId, @Param("isPublic") Boolean isPublic);

    List<VoiceModel> selectPublicModels(@Param("offset") int offset, 
                                        @Param("limit") int limit);

    int countPublicModels();

    int update(VoiceModel voiceModel);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    void incrementUseCount(@Param("id") Long id);
}
