package com.yupi.yuoj.judge;

import cn.hutool.json.JSONUtil;
import com.yupi.yuoj.common.ErrorCode;
import com.yupi.yuoj.exception.BusinessException;
import com.yupi.yuoj.judge.codesandbox.CodeSandBox;
import com.yupi.yuoj.judge.codesandbox.CodeSandBoxFactory;
import com.yupi.yuoj.judge.codesandbox.CodeSandBoxProxy;
import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeRequest;
import com.yupi.yuoj.judge.codesandbox.model.ExecuteCodeResponse;
import com.yupi.yuoj.judge.codesandbox.strategy.*;
import com.yupi.yuoj.model.dto.question.JudgeCase;
import com.yupi.yuoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.yuoj.model.entity.Question;
import com.yupi.yuoj.model.entity.QuestionSubmit;
import com.yupi.yuoj.model.enums.QuestionSubmitStatusEnum;
import com.yupi.yuoj.service.QuestionService;
import com.yupi.yuoj.service.QuestionSubmitService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 判题逻辑的具体实现类
 */
@Service
public class JudgeServiceImpl implements JudgeService {

    @Value("${codeSandBox.type:example}")
    private String type;

    @Resource
    private QuestionSubmitService questionSubmitService;

    @Resource
    private QuestionService questionService;

    @Override
    public QuestionSubmit doJudge(long questionSubmitId) {
        // 1.通过提交的id获取到提交记录
        QuestionSubmit questionSubmit = questionSubmitService.getById(questionSubmitId);
        if (questionSubmit == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "提交信息不存在");
        }
        Long questionId = questionSubmit.getQuestionId();
        Question question = questionService.getById(questionId);
        if (question == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目信息不存在");
        }
        // 2. 将提交记录封装为代码沙箱接收的类型
        //    2.1 调用沙箱之前我们需要将用户判题状态设置为running
        if (!questionSubmit.getStatus().equals(QuestionSubmitStatusEnum.WAITING.getValue())) {
            // 当前不是等待中，就是正在判题中，直接报错，给他一个大嘴巴子
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "你急啥！！！");
        }


        //    2.2 将当前需要判题的数据设置为运行中  【不要使用questionSubmit 而是创建一个其他的类  保证初始值的清洁】
        QuestionSubmit questionSubmitUpdate = new QuestionSubmit();
        questionSubmitUpdate.setId(questionSubmitId);
        questionSubmitUpdate.setStatus(QuestionSubmitStatusEnum.RUNNING.getValue());
        //    2.3 将新的状态更新到数据库，方便用户查看到
        boolean update = questionSubmitService.updateById(questionSubmitUpdate);
        if (!update) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新错误");
        }


        // 3.交给代码沙箱获取到运行结果
        //      3.1 获取到代码沙箱
        CodeSandBox codeSandBox = CodeSandBoxFactory.newInstance(type);
        CodeSandBoxProxy codeSandBoxProxy = new CodeSandBoxProxy(codeSandBox);
        //      3.2 创建喂给代码沙箱的参数
        String code = questionSubmit.getCode();
        String language = questionSubmit.getLanguage();
        // List<String> inputList = List.of("1 2", "3, 4");
        String judgeCase = question.getJudgeCase();
        List<JudgeCase> judgeCaseList = JSONUtil.toList(judgeCase, JudgeCase.class);
        //      3.2.1 我们只投喂给代码沙箱输入用例
        List<String> inputList = judgeCaseList.stream().map(JudgeCase::getInput).collect(Collectors.toList());
        //      3.3 最终创建过程
        ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                .code(code)
                .language(language)
                .inputList(inputList)
                .build();
        //      3.4 执行代码获取结果
        ExecuteCodeResponse executeCodeResponse = codeSandBoxProxy.executeCode(executeCodeRequest);


        /**
         * 如果我们不把不同语言使用if-else管理起来   题目配置/限制信息不同的语言也是不同的
         * 我们使用策略模式将所有的 语言使用具体策略类代替，调用时只需创建不同的语言类实现的继承方法就能解决
         */
        // todo 选择不同语言类型进行不同的策略 【如果是java语言的判题逻辑？......】
        // JudgeStrategy judgeStrategy = new DefaultJudgeStrategy();
        // if ("java".equals(language)) {        // 这个代码扩展性不好，我们再次使用 简单工厂  进行优化
        //     judgeStrategy = new JavaLanguageJudgeStrategy();
        // }

        JudgeContext judgeContext = new JudgeContext();
        // 封装环境上下文
        judgeContext.setJudgeInfo(executeCodeResponse.getJudgeInfo());
        judgeContext.setOutputList(executeCodeResponse.getOutput());
        judgeContext.setInputList(inputList);
        judgeContext.setQuestion(question);
        judgeContext.setJudgeCaseList(judgeCaseList);
        judgeContext.setQuestionSubmit(questionSubmit);
        // JudgeInfo judgeInfo = judgeStrategy.doJudge(judgeContext);
        /**上述直接俄转化为**/
        JudgeManager judgeManager = new JudgeManager();
        JudgeInfo judgeInfo = judgeManager.doJudgeByManager(judgeContext);

        // 修改判题信息【是否成功判题而不是 题目正确提交】
        questionSubmitUpdate = new QuestionSubmit();
        questionSubmitUpdate.setId(questionSubmitId);
        questionSubmitUpdate.setJudgeInfo(JSONUtil.toJsonStr(judgeInfo));
        questionSubmitUpdate.setStatus(QuestionSubmitStatusEnum.SUCCESS.getValue());
        update = questionSubmitService.updateById(questionSubmitUpdate);
        if (!update) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "更新失败");
        }

        // 返回最新数据
        QuestionSubmit questionSubmitResult = questionSubmitService.getById(questionSubmitId);
        return questionSubmitResult;
        // // 4.根据获取到的沙箱返回信息，设置题目状态。 默认为ACCEPTED
        // JudgeInfoMessageEnum judgeInfoMessageEnum = JudgeInfoMessageEnum.ACCEPTED;
        // // 4.1 判断输出与预期是否相等 【先判断 数量 后判断结果】
        // List<String> outputList = executeCodeResponse.getOutput();
        // if (outputList.size() != inputList.size()) {
        //     judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
        //     return xxx;
        // }
        // for (int i = 0; i < judgeCaseList.size(); i++) {
        //     if (!judgeCaseList.get(i).equals(outputList.get(i))) {
        //         judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
        //         return xxx;
        //     }
        // }
        // // 校验题目配置信息【限制】
        // String judgeConfig = question.getJudgeConfig();
        // JudgeConfig needJudgeConfig = JSONUtil.toBean(judgeConfig, JudgeConfig.class);
        // Long needTimeLimit = needJudgeConfig.getTimeLimit();
        // Long needMemoryLimit = needJudgeConfig.getMemoryLimit();
        //
        // JudgeInfo judgeInfo = executeCodeResponse.getJudgeInfo();
        // Long time = judgeInfo.getTime();
        // Long memory = judgeInfo.getMemory();
        //
        // if (time > needTimeLimit) {
        //     judgeInfoMessageEnum = JudgeInfoMessageEnum.RUNTIME_ERROR;
        //     return xxx;
        // }
        // if (memory > needMemoryLimit) {
        //     judgeInfoMessageEnum = JudgeInfoMessageEnum.MEMORY_LIMIT_EXCEEDED;
        //     return xxx;
        // }
        //
        // return null;
    }
}
