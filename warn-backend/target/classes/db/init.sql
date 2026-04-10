CREATE TABLE IF NOT EXISTS warning_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    data_type VARCHAR(20) NOT NULL,
    module_type VARCHAR(20),
    occurred_at DATE NOT NULL,
    total_count INT NOT NULL,
    sent_count INT NOT NULL,
    feedback_count INT NOT NULL,
    no_feedback_count INT NOT NULL,
    push_total INT NOT NULL,
    correct_count INT NOT NULL,
    wrong_count INT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

INSERT INTO warning_record (data_type, module_type, occurred_at, total_count, sent_count, feedback_count, no_feedback_count, push_total, correct_count, wrong_count, created_at, updated_at)
SELECT 'DISPATCH', NULL, CURDATE(), 100, 80, 70, 20, 0, 0, 0, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM warning_record)
UNION ALL
SELECT 'PUSH', 'BORDER', CURDATE(), 0, 0, 0, 0, 120, 108, 12, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM warning_record)
UNION ALL
SELECT 'PUSH', 'ANTI', CURDATE(), 0, 0, 0, 0, 90, 84, 6, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM warning_record);
