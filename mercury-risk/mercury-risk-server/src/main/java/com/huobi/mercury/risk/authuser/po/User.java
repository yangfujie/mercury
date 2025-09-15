package com.huobi.mercury.risk.authuser.po;

import lombok.*;

import java.io.Serializable;

/**
 * 登录用户
 *
 * @author Zhihong Miao
 * @since 2021-08-21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    private Long id;

    /**
     * 用户名
     */
    private String userName;

}
