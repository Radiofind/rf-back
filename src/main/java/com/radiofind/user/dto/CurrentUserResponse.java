package com.radiofind.user.dto;

import com.radiofind.user.entity.AccountType;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponse {

  private String name;

  private String surname;

  private String email;

  private String avatarUrl;

  private AccountType accountType;

  private boolean onboardingCompleted;
}
