package uz.pdp.springbootecommerce.bot.factory.inline;


import uz.pdp.springbootecommerce.bot.entity.Product;
import uz.pdp.springbootecommerce.bot.factory.InlineKeyboardMarkupFactory;
import uz.pdp.springbootecommerce.bot.factory.wrapper.RecordWrapper;

import java.util.List;

import static uz.pdp.springbootecommerce.bot.enums.CallBackQueryStarting.PRODUCT;


public class ProductInlineKeyboardFactory extends InlineKeyboardMarkupFactory<Product> {
    public ProductInlineKeyboardFactory(List<Product> records, int columns) {
        super(records, columns);
    }

    @Override
    protected RecordWrapper wrapper(Product product) {
        return RecordWrapper.builder()
                .id(product.getId())
                .name(product.getName())
                .command(PRODUCT.getValue())
                .build();
    }
}
