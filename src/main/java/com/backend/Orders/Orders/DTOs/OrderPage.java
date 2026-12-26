package com.backend.Orders.Orders.DTOs;

import java.util.List;

public record OrderPage(List<AdminGetOrderDetails> orders, boolean hasMore) {}