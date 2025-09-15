package marco.ecom.dto.user;

import lombok.Data;

@Data
public class LoginResponse  {

    private String token;
    private  CreateUserResonse user;

}
