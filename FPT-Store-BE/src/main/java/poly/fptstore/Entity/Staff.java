package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Staff {

    @JsonIgnore
    private String username;

    private String fullname;
    private String phone;
    private String gender;

    private List<String> permissions;
}
