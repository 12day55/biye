package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.dto.LoginRequest;
import edu.nuc.powerimsback.vo.LoginResponse;
import edu.nuc.powerimsback.vo.UserInfoVO;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UserInfoVO getCurrentUserInfo();
}
