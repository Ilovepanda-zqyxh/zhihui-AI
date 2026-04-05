package com.xuh.answer.controller;

import cn.hutool.core.io.FileUtil;
import com.xuh.answer.common.BaseResponse;
import com.xuh.answer.common.ErrorCode;
import com.xuh.answer.common.ResultUtils;
import com.xuh.answer.constant.FileConstant;
import com.xuh.answer.exception.BusinessException;
import com.xuh.answer.exception.ThrowUtils;
import com.xuh.answer.manager.CosManager;
import com.xuh.answer.mapper.UserAnswerMapper;
import com.xuh.answer.model.dto.file.UploadFileRequest;
import com.xuh.answer.model.dto.statistic.AppAnswerCountDTO;
import com.xuh.answer.model.dto.statistic.AppAnswerResultCountDTO;
import com.xuh.answer.model.entity.User;
import com.xuh.answer.model.enums.FileUploadBizEnum;
import com.xuh.answer.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * App 统计分析接口
 *
 * @author <a href="https://github.com/Ilovepanda-zqyxh">程序员鱼�?/a>
 * @from <a href="https://github.com/Ilovepanda-zqyxh">GitHub</a>
 */
@RestController
@RequestMapping("/app/statistic")
@Slf4j
public class AppStatisticController {

    @Resource
    private UserAnswerMapper userAnswerMapper;

    /**
     * 热门应用及回答数统计（top 10�?     *
     * @return
     */
    @GetMapping("/answer_count")
    public BaseResponse<List<AppAnswerCountDTO>> getAppAnswerCount() {
        return ResultUtils.success(userAnswerMapper.doAppAnswerCount());
    }

    /**
     * 某应用回答结果分布统�?     *
     * @param appId
     * @return
     */
    @GetMapping("/answer_result_count")
    public BaseResponse<List<AppAnswerResultCountDTO>> getAppAnswerResultCount(Long appId) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR);
        return ResultUtils.success(userAnswerMapper.doAppAnswerResultCount(appId));
    }
}
