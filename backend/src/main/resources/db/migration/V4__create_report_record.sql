-- V2: reporting module
CREATE TABLE report_record (
                               id           BIGSERIAL    PRIMARY KEY,
                               title        VARCHAR(150) NOT NULL,
                               report_type  VARCHAR(30)  NOT NULL,
                               period_start DATE         NOT NULL,
                               period_end   DATE         NOT NULL,
                               summary      TEXT         NOT NULL,
                               generated_by VARCHAR(100) NOT NULL,
                               generated_at TIMESTAMP    NOT NULL
);

CREATE INDEX idx_report_generated_at ON report_record (generated_at);