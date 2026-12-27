package com.sellerops.settlement;

import com.sellerops.order.Channel;
import java.time.Instant;

/** One imported file in the list. */
public record FileRow(Long id, Channel channel, String fileName, String importedBy, Instant createdAt, Long lineCount,
                      Long openCount) {
}
