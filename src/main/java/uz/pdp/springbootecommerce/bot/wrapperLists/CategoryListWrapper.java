package uz.pdp.springbootecommerce.bot.wrapperLists;

import lombok.*;
import uz.pdp.springbootecommerce.entities.Category;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CategoryListWrapper {
     private List<Category> categoryList;
}
