package com.elyjah.ticket;

import com.elyjah.ticket.entity.TicketInfo;
import com.elyjah.ticket.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TicketServiceApplicationTests {

    @Autowired
    private TicketService ticketService;

    @Test
    void contexTicket() {
        String result = ticketService.createTicket("测试","地址发生的","22");
        System.out.println(result);
    }
    
    @Test
    void queryTicketInfo() {
        TicketInfo ticketInfo = ticketService.queryTicket("BT-JY-1797687375233-2543");
        System.out.println(ticketInfo);
    }

}
