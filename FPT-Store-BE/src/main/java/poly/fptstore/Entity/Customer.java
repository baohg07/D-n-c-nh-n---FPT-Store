package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.annotate.JsonIgnore;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {

    @JsonIgnore
    private String username;

    private String fullname;
    private long birthday;
    private String gender;
}
