package az.ingress.userms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.userms.model.dto.UserResponseDto;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.repository.UserRepository;
import az.ingress.userms.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static az.ingress.userms.model.enums.Exceptions.NOT_FOUND;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    @Override
    public UserResponseDto getUserDetailsById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ApplicationException(NOT_FOUND, id));
        return new UserResponseDto(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail());
    }
}
