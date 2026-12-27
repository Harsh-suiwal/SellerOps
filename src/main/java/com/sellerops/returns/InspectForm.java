package com.sellerops.returns;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/** Result of inspecting each returned line. */
public class InspectForm {

    @Valid
    private List<Line> lines = new ArrayList<>();

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }

    /** One returned line. */
    public static class Line {

        @NotNull
        private Long lineId;

        @NotNull(message = "Choose a result")
        private Disposition disposition;

        public Long getLineId() {
            return lineId;
        }

        public void setLineId(Long lineId) {
            this.lineId = lineId;
        }

        public Disposition getDisposition() {
            return disposition;
        }

        public void setDisposition(Disposition disposition) {
            this.disposition = disposition;
        }
    }
}
