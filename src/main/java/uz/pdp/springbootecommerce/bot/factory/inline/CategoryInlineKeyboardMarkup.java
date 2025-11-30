package uz.pdp.springbootecommerce.bot.factory.inline;

import uz.pdp.springbootecommerce.bot.entity.Category;
import uz.pdp.springbootecommerce.bot.factory.InlineKeyboardMarkupFactory;
import uz.pdp.springbootecommerce.bot.factory.wrapper.RecordWrapper;

import java.util.List;

public class CategoryInlineKeyboardMarkup extends InlineKeyboardMarkupFactory<Category> {

    public CategoryInlineKeyboardMarkup(List<Category> records, int colCount) {
        super(records, colCount);
    }

    @Override
    protected RecordWrapper wrapper(Category category) {
        return RecordWrapper.builder()
                .id(category.getId())
                .name(category.getName())
                .command("CATEGORY")
                .build();
    }
}