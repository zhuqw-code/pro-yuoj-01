// package com.yupi.yuoj.controller;
//
// import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
// import com.yupi.yuoj.annotation.AuthCheck;
// import com.yupi.yuoj.common.BaseResponse;
// import com.yupi.yuoj.common.ErrorCode;
// import com.yupi.yuoj.common.ResultUtils;
// import com.yupi.yuoj.constant.UserConstant;
// import com.yupi.yuoj.exception.BusinessException;
// import com.yupi.yuoj.model.dto.question.QuestionQueryRequest;
// import com.yupi.yuoj.model.dto.questionsubmit.QuestionSubmitAddRequest;
// import com.yupi.yuoj.model.dto.questionsubmit.QuestionSubmitQueryRequest;
// import com.yupi.yuoj.model.entity.Question;
// import com.yupi.yuoj.model.entity.QuestionSubmit;
// import com.yupi.yuoj.model.entity.User;
// import com.yupi.yuoj.model.vo.QuestionSubmitVO;
// import com.yupi.yuoj.service.QuestionSubmitService;
// import com.yupi.yuoj.service.UserService;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
// import javax.servlet.http.HttpServletRequest;
//
// /**
//  * 题目提交接口
//  *
//  * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
//  * @from <a href="https://yupi.icu">编程导航知识星球</a>
//  */
// @RestController
// @RequestMapping("/question_submit")
// @Slf4j
// public class QuestionSubmitController {
//
//     @Resource
//     private QuestionSubmitService questionSubmitService;
//
//     @Resource
//     private UserService userService;
//
//     /**
//      * 点赞 / 取消点赞
//      *
//      * @param questionSubmitAddRequest
//      * @param request
//      * @return resultNum 本次点赞变化数
//      */
//     @PostMapping("/")
//     public BaseResponse<Long> doQuestionSubmit(@RequestBody QuestionSubmitAddRequest questionSubmitAddRequest,
//             HttpServletRequest request) {
//         if (questionSubmitAddRequest == null || questionSubmitAddRequest.getQuestionId() <= 0) {
//             throw new BusinessException(ErrorCode.PARAMS_ERROR);
//         }
//         // 登录才能点赞
//         final User loginUser = userService.getLoginUser(request);
//         Long result = questionSubmitService.doQuestionSubmit(questionSubmitAddRequest, loginUser);
//         return ResultUtils.success(result);
//     }
//
//     /**
//      * 分页获取题目提交列表（仅管理员可看，其他用户只能看到公开信息）故我们需要脱敏
//      *
//      * @param questionSubmitQueryRequest
//      * @return
//      */
//     // 目的：用户/管理员可以查询对应的题目列表
//     // 实现：先将前端返回的对象使用QuestionSubmitQueryRequest接收，并使用这些数据封装QueryWrapper对象
//     //       之后通过分页查询将所有提交记录查询到，对翻页查询的数据进行筛选 + 脱敏
//     @PostMapping("/list/page")
//     public BaseResponse<Page<QuestionSubmitVO>> listQuestionSubmitByPage(@RequestBody QuestionSubmitQueryRequest questionSubmitQueryRequest,
//                                                                          HttpServletRequest request) {
//         long current = questionSubmitQueryRequest.getCurrent();
//         long size = questionSubmitQueryRequest.getPageSize();
//         // 下面直接使用 mybatis-plus为我们提供的用来进行分页查询的方法
//         // 但是仅仅只是数据库中的信息。我们还需要对数据进行脱敏
//         Page<QuestionSubmit> questionSubmitPage = questionSubmitService.page(new Page<>(current, size),
//                 questionSubmitService.getQueryWrapper(questionSubmitQueryRequest));
//
//         // 脱敏的细节【注意】
//         // todo 为啥不直接从 QuestionSubmitQueryRequest 中直接取出用户信息呢？ 可能原因我们不需要前端传入用户id，而是后端直接通过request获取
//         User loginUser = userService.getLoginUser(request);
//         // return ResultUtils.success(questionSubmitService.getQuestionSubmitVOPage(questionSubmitPage, request));
//         return ResultUtils.success(questionSubmitService.getQuestionSubmitVOPage(questionSubmitPage, loginUser));
//     }
//
//
// }
