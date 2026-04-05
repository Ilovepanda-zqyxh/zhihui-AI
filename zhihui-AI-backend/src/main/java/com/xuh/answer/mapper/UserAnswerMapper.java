package com.xuh.answer.mapper;

import com.xuh.answer.model.dto.statistic.AppAnswerCountDTO;
import com.xuh.answer.model.dto.statistic.AppAnswerResultCountDTO;
import com.xuh.answer.model.entity.UserAnswer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author xuh
* @description 针对表【zh_user_answer(用户答题记录)】的数据库操作Mapper
* @createDate 2024-05-09 20:41:03
* @Entity com.xuh.answer.model.entity.UserAnswer
*/
public interface UserAnswerMapper extends BaseMapper<UserAnswer> {

    @Select("select appId, count(userId) as answerCount from zh_user_answer\n" +
            "    group by appId order by answerCount desc limit 10;")
    List<AppAnswerCountDTO> doAppAnswerCount();


    @Select("select resultName, count(resultName) as resultCount from zh_user_answer\n" +
            "    where appId = #{appId}\n" +
            "    group by resultName order by resultCount desc;")
    List<AppAnswerResultCountDTO> doAppAnswerResultCount(Long appId);
}
