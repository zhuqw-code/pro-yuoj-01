package com.yupi.yuoj.model.dto.questionsubmit;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yupi.yuoj.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 创建请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)     // 继承父类需要重写去 equals 和 hashCode 方法，这样判断对象才会更准确
public class QuestionSubmitQueryRequest extends PageRequest implements Serializable {

    /**
     * 编程语言
     */
    private String language;

    /**
     * 提交状态
     */
    private Integer state;

    /**
     * 题目 id
     */
    private Long questionId;

    /**
     * 用户/创建 id  (因为会从session中取)
     */
    private Long userId;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}