package poly.fptstore.Entity;

import lombok.Data;
import net.minidev.json.annotate.JsonIgnore;

@Data
public class Role {

    @JsonIgnore
    private String role_ID;

    private String name;
}
