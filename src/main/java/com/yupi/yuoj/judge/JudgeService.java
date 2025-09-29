package com.yupi.yuoj.judge;

import com.yupi.yuoj.model.entity.QuestionSubmit;
import com.yupi.yuoj.model.vo.QuestionSubmitVO;

/**
 * 通过用户返回的提交号，将代码传递给代码沙箱进行运行，将运行后的信息存储到数据库并将结果返回给前端
 * 扩展： 如何实现多种语言的来回切换 【策略模式】
 * 业务流程：
 * 1.通过提交的id获取到提交记录
 * 1.1 这里就要更改提交信息的状态为running，我们要迅速将提交状态变为running中，
 * 并且只对running的数据进行判题。避免了用户重复提交代码。相当于加了已成锁
 * 2.将提交记录封装为代码沙箱接收的类型
 * 2.1 我们需要对不同类型的语言调用不同的算法，并且要避免判题逻辑的复杂度，并保证代码的扩展性
 * 2.2 我们使用策略模式：将所有的语言算法都指向xxx接口，然后
 * 3.交给代码沙箱获取到运行结果
 * 4.根据获取到的沙箱返回信息，设置题目状态。
 */
public interface JudgeService {
    /**
     * 判题逻辑
     *
     * @param questionSubmitId 从数据库中获取到 提交记录id
     * @return 返回最终测试结果
     */
    public QuestionSubmit doJudge(long questionSubmitId);
}
