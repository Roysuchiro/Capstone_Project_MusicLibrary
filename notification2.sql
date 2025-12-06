use music_library;
DROP TABLE IF EXISTS notifications;
CREATE TABLE notifications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    userId INT NULL,
    message VARCHAR(500) NOT NULL,
    isRead TINYINT(1) DEFAULT 0,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_userId (userId),
    INDEX idx_userId_isRead (userId, isRead)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

show create table notifications;

