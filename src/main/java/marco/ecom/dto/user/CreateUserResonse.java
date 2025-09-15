package marco.ecom.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import marco.ecom.dto.role.RoleDTO;

import java.util.List;

@Data
public class CreateUserResonse {

    public  Long id;
    public String name;
    public  String lastname;
    public String email;
    public String phone;
    public  String image;

    @JsonProperty("notification_token")
    public String notificationToken;

    List<RoleDTO> roles;
}
