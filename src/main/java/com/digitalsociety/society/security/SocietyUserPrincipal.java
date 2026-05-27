package com.digitalsociety.society.security;

import com.digitalsociety.society.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SocietyUserPrincipal {
    private final String userId;
    private final Role role;
    private final Long societyId; // for SOCIETY_ADMIN scoping
}