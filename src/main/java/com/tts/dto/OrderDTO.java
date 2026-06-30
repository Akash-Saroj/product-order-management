package com.tts.dto;




import java.util.List;

import lombok.Data;
@Data
public class OrderDTO {
    private List<CartItemDTO> cartItems;

   
}

