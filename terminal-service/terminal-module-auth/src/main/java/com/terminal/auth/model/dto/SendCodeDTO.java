package com.terminal.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author smile
 * @create 26-7-7 21:48
 */

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class SendCodeDTO extends BaseDTO {

    private String email;

}
