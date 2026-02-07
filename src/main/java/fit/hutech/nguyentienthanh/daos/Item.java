package fit.hutech.nguyentienthanh.daos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long bookId;
    private String bookName;
    private Double price;
    private int quantity;
    private String image;
}
