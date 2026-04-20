package com.ruleengine.service;

import com.ruleengine.dto.LoginRequest;
import com.ruleengine.dto.LoginResponse;
import com.ruleengine.dto.RegisterRequest;
import com.ruleengine.entity.Condition;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleGroup;
import com.ruleengine.entity.User;
import com.ruleengine.exception.DuplicateResourceException;
import com.ruleengine.repository.ConditionRepository;
import com.ruleengine.repository.RuleGroupRepository;
import com.ruleengine.repository.RuleRepository;
import com.ruleengine.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final RuleGroupRepository groupRepository;
    private final RuleRepository ruleRepository;
    private final ConditionRepository conditionRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtService.generateToken(userDetails);

        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();

        return LoginResponse.builder()
            .token(token)
            .username(user.getUsername())
            .fullName(user.getFullName())
            .role(user.getRole())
            .expiresIn(jwtService.getExpiration())
            .build();
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setRole("USER");
        user.setEnabled(true);

        userRepository.save(user);
        createDefaultSampleData(user.getUsername(), user.getFullName());

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtService.generateToken(userDetails);

        return LoginResponse.builder()
            .token(token)
            .username(user.getUsername())
            .fullName(user.getFullName())
            .role(user.getRole())
            .expiresIn(jwtService.getExpiration())
            .build();
    }

    private void createDefaultSampleData(String username, String fullName) {
        RuleGroup group = new RuleGroup();
        group.setName("Getting Started");
        group.setDescription("Sample rule group created for your new account.");
        group.setProjectName("Welcome Demo");
        group.setEnabled(true);
        group.setCreatedBy(username);
        RuleGroup savedGroup = groupRepository.save(group);

        Rule rule = new Rule();
        rule.setGroup(savedGroup);
        rule.setName("Welcome Rule");
        rule.setDescription("A starter rule to help you learn rule creation, editing, and evaluation.");
        rule.setPriority(100);
        rule.setEnabled(true);
        rule.setFireMode("FIRST_MATCH");
        rule.setCreatedBy(username);
        rule.setOutputTemplate(Map.of(
            "welcomeMessage", "Welcome {{fullName}} to Rule Engine!",
            "nextSteps", "You can edit or delete this rule to learn how it works."
        ));
        Rule savedRule = ruleRepository.save(rule);

        Condition root = new Condition();
        root.setRule(savedRule);
        root.setConditionType("LEAF");
        root.setFieldName("userType");
        root.setOperator("EQUALS");
        root.setFieldValue("NEW");
        root.setFieldType("STRING");
        root.setDisplayOrder(0);
        conditionRepository.save(root);
    }
}
