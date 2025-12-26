package poly.fptstore.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductSpecs {

    private String screen;
    private String cpu;
    private String battery;
    private String camera;
    private String ram;
    private String weight;

}
