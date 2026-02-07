package fit.hutech.nguyentienthanh.daos;

import lombok.Data;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Item> items = new ArrayList<>();

    public void addItems(Item item) {
        boolean isExist = items.stream().filter(i -> Objects.equals(i.getBookId(), item.getBookId()))
                .findFirst()
                .map(i -> {
                    i.setQuantity(i.getQuantity() + item.getQuantity());
                    return true;
                })
                .orElse(false);
        if (!isExist) {
            items.add(item);
        }
    }

    public void removeItems(Long bookId) {
        items.removeIf(item -> Objects.equals(item.getBookId(), bookId));
    }

    public void updateItems(Long bookId, int quantity) {
        items.stream()
                .filter(item -> Objects.equals(item.getBookId(), bookId))
                .forEach(item -> item.setQuantity(quantity));
    }
}
