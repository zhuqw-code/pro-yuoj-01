package com.yupi.yuoj.judge.codesandbox.strategy;

import com.yupi.yuoj.model.dto.question.JudgeCase;
import com.yupi.yuoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.yuoj.model.entity.Question;
import com.yupi.yuoj.model.entity.QuestionSubmit;
import lombok.Data;

import java.util.List;

/**
 * 策略上下文
 */
@Data
public class JudgeContext {
    /**
     * 代码沙箱返回的运行信息
     */
    private JudgeInfo judgeInfo;

    /**
     * 代码沙箱返回的数据
     */
    public List<String> outputList;

    /**
     * 题目属兔信息
     */
    private List<String> inputList;

    /**
     * 因为要根据Question获取到 JudgeConfig题目限制的信息 + 题目的默认输出样例 question ->  judgeCase -> judgeCaseList
     */
    private Question question;

    /**
     * 提交记录信息
     */
    private QuestionSubmit questionSubmit;

    /**
     * 数据库中json串转化后的对象
     */
    private List<JudgeCase> judgeCaseList;
}
