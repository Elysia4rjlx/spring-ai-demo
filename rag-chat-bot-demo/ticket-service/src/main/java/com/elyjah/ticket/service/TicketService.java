package com.elyjah.ticket.service;

import com.elyjah.ticket.entity.TicketInfo;
import com.elyjah.ticket.mapper.TicketMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class TicketService {

    @Autowired
    private TicketMapper ticketMapper;

    /**
     * 创建工单
     * @param title
     * @param description
     * @param relatedChatId
     * @return
     */
    @Tool(description = "根据工单标题，描述和关联会话ID来创建工单")
    public String createTicket(
            @ToolParam(description = "工单标题, 不能为空") String title,
            @ToolParam(description = "工单详细描述, 不能为空") String description,
            @ToolParam(description = "工单关联的会话ID, 不能为空") String relatedChatId) {

        log.info("创建工单, title:{}, description:{}, relatedChatId:{}", title, description, relatedChatId);

        if (!StringUtils.hasText(title)) {
            return "创建工单失败: 缺少必填参数'title'";
        }
        if (!StringUtils.hasText(description)) {
            return "创建工单失败: 缺少必填参数'description'";
        }
        if (!StringUtils.hasText(relatedChatId)) {
            return "创建工单失败: 缺少必填参数'relatedChatId'";
        }

        TicketInfo ticketInfo = parseTicketInfo(title, description, relatedChatId);
        try {
            ticketMapper.insertTicketByDefault(ticketInfo);
            return String.format("工单创建成功, 工单号:%s", ticketInfo.getTicketId());
        } catch (Exception e) {
            // 不抛异常，避免 MCP 崩溃
            return "工单创建失败:" + e.getMessage();
        }
    }

    /**
     * 查询工单信息
     * @param ticketId
     * @return
     */
    @Tool(description = "根据工单ID查询工单信息")
    public TicketInfo queryTicket(
            @ToolParam(description = "工单ID, 不能为空") String ticketId) {
        log.info("查询工单, ticketId:{}", ticketId);

        if(!StringUtils.hasText(ticketId)) {
            return null;
        }
        return ticketMapper.selectByTicketId(ticketId);
    }

    /** 生成工单编号: BT-JY-时间戳-随机数 */
    private String generateTicketId() {
        return String.format("BT-JY-%d-%04d", System.currentTimeMillis(),
                ThreadLocalRandom.current().nextInt(1000, 10000));
    }

    private TicketInfo parseTicketInfo(String title, String description, String relatedChatId) {
        TicketInfo ticketInfo = new TicketInfo();
        ticketInfo.setTicketId(generateTicketId());
        ticketInfo.setTitle(title.trim());
        ticketInfo.setDescription(description.trim());
        ticketInfo.setRelatedChatId(relatedChatId.trim());
        return ticketInfo;
    }
}
