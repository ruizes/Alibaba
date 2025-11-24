-- ----------------------------
-- Table structure for `product_review`
-- ----------------------------
DROP TABLE IF EXISTS `product_review`;
CREATE TABLE `product_review` (
  `review_id` int(11) NOT NULL AUTO_INCREMENT,
  `product_id` int(11) NOT NULL,
  `username` varchar(20) NOT NULL,
  `rating` int(1) NOT NULL COMMENT '评分1-5星',
  `review_content` text NOT NULL,
  `review_date` datetime NOT NULL,
  `helpful_count` int(11) DEFAULT '0',
  `status` int(1) DEFAULT '1' COMMENT '1:显示, 0:隐藏',
  PRIMARY KEY (`review_id`),
  KEY `product_review_product_id_fk` (`product_id`),
  KEY `product_review_username_fk` (`username`),
  CONSTRAINT `product_review_product_id_fk` FOREIGN KEY (`product_id`) REFERENCES `product` (`product _id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `product_review_username_fk` FOREIGN KEY (`username`) REFERENCES `users` (`username`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- ----------------------------
-- Table structure for `review_keyword`
-- ----------------------------
DROP TABLE IF EXISTS `review_keyword`;
CREATE TABLE `review_keyword` (
  `keyword_id` int(11) NOT NULL AUTO_INCREMENT,
  `product_id` int(11) NOT NULL,
  `keyword` varchar(50) NOT NULL,
  `type` int(1) NOT NULL COMMENT '1:好评关键词, 0:差评关键词',
  `count` int(11) DEFAULT '1',
  PRIMARY KEY (`keyword_id`),
  KEY `review_keyword_product_id_fk` (`product_id`),
  CONSTRAINT `review_keyword_product_id_fk` FOREIGN KEY (`product_id`) REFERENCES `product` (`product _id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;