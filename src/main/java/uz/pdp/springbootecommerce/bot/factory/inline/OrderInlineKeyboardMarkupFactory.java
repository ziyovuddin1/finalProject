package uz.pdp.springbootecommerce.bot.factory.inline;


import uz.pdp.springbootecommerce.bot.entity.Order;
import uz.pdp.springbootecommerce.bot.factory.InlineKeyboardMarkupFactory;
import uz.pdp.springbootecommerce.bot.factory.wrapper.RecordWrapper;

import java.util.List;

import static uz.pdp.springbootecommerce.bot.enums.CallBackQueryStarting.ORDER;

public class OrderInlineKeyboardMarkupFactory extends InlineKeyboardMarkupFactory<Order> {
    public OrderInlineKeyboardMarkupFactory(List<Order> orders, int colCount) {
        super(orders, colCount);
    }

    @Override
    protected RecordWrapper wrapper(Order order) {
        return RecordWrapper.builder()
                .name(order.getOrderNumber())
                .command(ORDER.getValue())
                .id(order.getId())
                .build();
    }
}
