package com.yupi.yuoj.judge.codesandbox.strategy;

import cn.hutool.json.JSONUtil;
import com.yupi.yuoj.model.dto.question.JudgeCase;
import com.yupi.yuoj.model.dto.question.JudgeConfig;
import com.yupi.yuoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.yuoj.model.entity.Question;
import com.yupi.yuoj.model.enums.JudgeInfoMessageEnum;

import java.util.List;

/**
 * 默认的语言处理策略类  【相当于将代码沙箱返回的 judgeInfo  转换为  我们封装后的judgeInfo 返回给前端】
 */
public class JavaLanguageJudgeStrategy implements JudgeStrategy {
    @Override
    public JudgeInfo doJudge(JudgeContext judgeContext) {
        // 4.1 判断输出与预期是否相等 【先判断 数量 后判断结果】

        JudgeInfo judgeInfo = judgeContext.getJudgeInfo();
        List<String> outputList = judgeContext.getOutputList();
        List<String> inputList = judgeContext.getInputList();
        Question question = judgeContext.getQuestion();
        List<JudgeCase> judgeCaseList = judgeContext.getJudgeCaseList();

        JudgeInfoMessageEnum judgeInfoMessageEnum = JudgeInfoMessageEnum.COMPILE_ERROR;

        Long time = judgeInfo.getTime();
        Long memory = judgeInfo.getMemory();
        // 需要返回的参数
        JudgeInfo judgeInfoResponse = new JudgeInfo();
        judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
        judgeInfoResponse.setTime(time);
        judgeInfoResponse.setMemory(memory);

        if (outputList.size() != inputList.size()) {
            judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
            judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
            return judgeInfoResponse;
        }
        for (int i = 0; i < judgeCaseList.size(); i++) {
            if (!judgeCaseList.get(i).getOutput().equals(outputList.get(i))) {  // 要分别取出一个用例【输入，输出】的输出与outputList比较
                judgeInfoMessageEnum = JudgeInfoMessageEnum.WRONG_ANSWER;
                judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
                return judgeInfoResponse;
            }
        }
        // 校验题目配置信息【限制】
        String judgeConfig = question.getJudgeConfig();
        JudgeConfig needJudgeConfig = JSONUtil.toBean(judgeConfig, JudgeConfig.class);
        Long needTimeLimit = needJudgeConfig.getTimeLimit();
        Long needMemoryLimit = needJudgeConfig.getMemoryLimit();

        // 假如java判题默认运行浪费1s
        final Long JAVA_BASE_TIME = 1000l;
        if (time - JAVA_BASE_TIME > needTimeLimit) {
            judgeInfoMessageEnum = JudgeInfoMessageEnum.RUNTIME_ERROR;
            judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
            return judgeInfoResponse;
        }
        if (memory > needMemoryLimit) {
            judgeInfoMessageEnum = JudgeInfoMessageEnum.MEMORY_LIMIT_EXCEEDED;
            judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
            return judgeInfoResponse;
        }

        // 我们在开始设置的话会根据情况早点返回
        // JudgeInfo judgeInfoResponse = new JudgeInfo();
        // judgeInfoResponse.setMessage(judgeInfoMessageEnum.getText());
        // judgeInfoResponse.setTime(time);
        // judgeInfoResponse.setMemory(memory);
        judgeInfoResponse.setMessage(JudgeInfoMessageEnum.ACCEPTED.getText());
        return judgeInfoResponse;
    }
}
