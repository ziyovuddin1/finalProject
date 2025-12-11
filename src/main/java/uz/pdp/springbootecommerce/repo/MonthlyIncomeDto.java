package uz.pdp.springbootecommerce.repo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MonthlyIncomeDto {
    private String date;
    private Double income;
}


