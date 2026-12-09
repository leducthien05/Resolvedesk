package com.resolvedesk.ticket.entity.enums;

public enum TicketStatus {
    OPEN, // Ticket mới tạo, chưa có ai xử lý
    IN_PROGRESS, // Agent đang xử lý
    WAITING_FOR_CUSTOMER, // Khách ần bổ sung thông tin hoặc phản hồi
    RESOLVED, // Đã có hướng xử lý
    CLOSED // Đóng chính thức, không xử lý tiếp
}