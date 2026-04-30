package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.CreateUserCommand;
import com.delivery.farmacia.application.dto.command.UpdateUserCommand;
import com.delivery.farmacia.application.dto.response.UserAdminResponse;

import java.util.List;
import java.util.UUID;

public interface AdminUserUseCase {
    List<UserAdminResponse> listUsers();

    UserAdminResponse createUser(CreateUserCommand command);

    UserAdminResponse updateUser(UUID id, UpdateUserCommand command);

    void deleteUser(UUID id);
}

