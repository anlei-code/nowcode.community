package com.nowcode.community.util;

import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
public class SensitiveFilter {

    private static final Logger logger = LoggerFactory.getLogger(SensitiveFilter.class);

    private static final String REPLACEMENT = "***"; //常量替换

    //根节点
    private TrieNode rootNode = new TrieNode();

    //将一个敏感词添加到前缀树中
    private void  addKeyword(String keyword){
        TrieNode tempNode =  rootNode;

        for(int i = 0; i < keyword.length(); i++) {
            char c =keyword.charAt(i);
            TrieNode subNode = tempNode.getSubNode(c);

            if(subNode == null){
                subNode = new TrieNode();
                tempNode.addSubNode(c, subNode);
            }
            //指向子节点，进入下一个循环
            tempNode = subNode;

            // 设置结束的标识
            if(i == keyword.length()-1)
            {
                tempNode.setKeywordEnd(true);
            }

        }
    }

    // 过滤敏感词，返回过滤后的文本
    public String filter(String text){

        if (StringUtils.isBlank(text)){
            return null;
        }

        //指针1，指向树
        TrieNode tempNode = rootNode;

        //指针2，指向数组，不回溯
        int begin = 0;
        int position = 0;

        // 新建一个Stringbulider用于返回过滤后的
        StringBuilder filiter_text = new StringBuilder();

        while(position < text.length())
        {
            char c = text.charAt(position);

            //跳过符号
            if(isSymbol(c)){

                //若指针一是根节点，将此符号计入结果，让指针二向下走一步
                if(tempNode == rootNode) {
                    filiter_text.append(c);
                    begin++;
                }
                //无论符号在那个位置，指针三一直往下走
                position++;
                continue;
            }

            // 检查下级节点
            tempNode = tempNode.getSubNode(c);

            if(tempNode == null){
                //当前不存在敏感词
                filiter_text.append(text.charAt(begin));
                // 进入下一个位置
                position = ++begin;
                //归位树节点
                tempNode = rootNode;
            } else if(tempNode.isKeywordEnd){
                //发现敏感词，替换
                filiter_text.append(REPLACEMENT);
                // 指针进入到下一个位置
                begin = ++position;
                //归位树节点
                tempNode = rootNode;
            } else {
                //继续检查下一个字符
                position++;
            }

        }
        //将最后一批字符计入结果
        filiter_text.append(text.substring(begin));
        return filiter_text.toString();
    }

    @PostConstruct
    public void init(){

        try(
                InputStream is = this.getClass().getClassLoader().getResourceAsStream("sensitive-words.txt");

                BufferedReader  reader = new BufferedReader( new InputStreamReader(is)); //转换为字符流，再转换为缓冲流

        ) {
            String keyword;

            while ((keyword = reader.readLine()) != null){ //有数据进行

                // 添加到前缀树中
                this.addKeyword(keyword);

            }


        } catch (IOException e){
            logger.error("敏感过滤器初始化错误"+e.getMessage());
        }

    }

    //判断是否为符号

    private boolean isSymbol(Character c){

        //0X2E80~0x9FFF是东亚文字范围
        return !CharUtils.isAsciiAlphanumeric(c) && (c < 0x2E80 || c > 0x9FFF);

    }

    // 内部类，用于构建前缀树
    private class TrieNode{
        // 关键词结束的标识
        private boolean isKeywordEnd = false;

        // 子节点（Key是下级字符，value是下级节点）
        private Map<Character,TrieNode> subNodes = new HashMap<>();



        public boolean isKeywordEnd() {
            return isKeywordEnd;
        }

        public void setKeywordEnd(boolean keywordEnd) {
            isKeywordEnd = keywordEnd;
        }

        //添加子节点的方法
        public void addSubNode(Character c, TrieNode node){
            subNodes.put(c,node);
        }

        //获取子节点的方法
        public TrieNode getSubNode(Character c){
            return subNodes.get(c);
        }

    }
    
}
