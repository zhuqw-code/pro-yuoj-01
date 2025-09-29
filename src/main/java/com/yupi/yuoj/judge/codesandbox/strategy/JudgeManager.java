package com.yupi.yuoj.judge.codesandbox.strategy;

import com.yupi.yuoj.judge.codesandbox.model.JudgeInfo;
import com.yupi.yuoj.model.entity.QuestionSubmit;
import org.springframework.stereotype.Service;

/**
 * 将获取语言策略的if-else方法封装到这里，并且直接在这里调用对代码沙箱返回结果的分析
 */
@Service
public class JudgeManager {
    /**
     * 封装选择语言并且返回语言策略，外加直接调用方法
     *
     * @param judgeContext 这个参数可以在调用时传入  也可以将该类转化为抽象类，这样可以拥有JudgeContext对象
     * @return
     */
    public JudgeInfo doJudgeByManager(JudgeContext judgeContext) {
        // 获取输入的语言
        QuestionSubmit questionSubmit = judgeContext.getQuestionSubmit();
        String language = questionSubmit.getLanguage();
        JudgeStrategy judgeStrategy = new DefaultJudgeStrategy();
        if ("java".equals(language)) {
            judgeStrategy = new JavaLanguageJudgeStrategy();
        }
        return judgeStrategy.doJudge(judgeContext);
    }
}
