package com.nowcode.community.control;
import com.nowcode.community.util.CommunityUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import com.nowcode.community.service.AlphaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@Controller
@RequestMapping("/alpha")

public class alfacontroler {

    @RequestMapping("/hello")
    @ResponseBody
    public String sayhlleo() {
        return "Hello Spring Boot";
    }


    @Autowired
    private AlphaService alphaService;
    @RequestMapping("/data")
    @ResponseBody
    public String Getdata()
    {
        return alphaService.cheek();
    }
    @RequestMapping("/http")

    public void http(HttpServletRequest request, HttpServletResponse response) throws IOException {
        //获取请求
        System.out.println(request.getMethod());
        System.out.println(request.getServletPath());
        Enumeration<String> enumeration =request.getHeaderNames();
        while(enumeration.hasMoreElements())
        {
            String name=enumeration.nextElement();
            String value=request.getHeader(name);
            System.out.println(name+":"+value);
        }
        System.out.println(request.getParameter("code"));

        //返回响应数据
        response.setContentType("text/html;charset=utf-8");
        PrintWriter writer =response.getWriter();
        writer.write("<h1> 牛客网 </h1>");
    }
    // GET请求
    //  /students?current=1&limit=20

    @RequestMapping(path = "/student", method = RequestMethod.GET)
    @ResponseBody
    public String getStudents(
            @RequestParam(name = "current",defaultValue = "1") int current,
            @RequestParam(name = "limit",defaultValue = "10") int limit
    )
    {
        System.out.println(current);
        System.out.println(limit);
        return " some students";
    }
    //  /students?current=1&limit=20
    @RequestMapping(path = "/student/{id}", method = RequestMethod.GET)
    @ResponseBody
    public String getStudent(
            @PathVariable("id") int id
    )
    {
        System.out.println(id);
        return " a students";
    }

    // post 请求
    @RequestMapping(path = "/student", method = RequestMethod.POST)
    @ResponseBody
    public String saveStudent(
            @RequestParam(name = "name") String name,
            @RequestParam(name = "age") int age
    ) {
        System.out.println(name);
        System.out.println(age);
        return "success";
    }
    // 响应动态html数据
    @RequestMapping(path = "/teacher", method = RequestMethod.GET)
    public ModelAndView getTheacher() {
        ModelAndView mav=new ModelAndView();
        mav.addObject("name","张三");
        mav.addObject("age","30");
        mav.setViewName("/demo/view");
        return mav;
    }
    @RequestMapping(path = "/school", method = RequestMethod.GET)
    public String getSchool(Model model) {
        model.addAttribute("name","北京大学");
        model.addAttribute("age","25");
        return "/demo/view";
    }
    //响应jason数据（异步请求）
    // JAVA 对象 -> JSON字符串->js对象
    @RequestMapping(path = "/emp", method = RequestMethod.GET)
    @ResponseBody
    public Map<String,Object> getEmp() {
        Map<String,Object> emp=new HashMap();
        emp.put("name","张三");
        emp.put("age","23");
        emp.put("salary","4000.00");
        return emp;
    }

    @RequestMapping(path = "/emps", method = RequestMethod.GET)
    @ResponseBody
    public List<Map<String,Object>> getEmps() {
        List<Map<String,Object>> list = new ArrayList<>();
        Map<String,Object> emp=new HashMap();
        emp.put("name","张三");
        emp.put("age","23");
        emp.put("salary","4000.00");
        list.add(emp);

        emp.put("name","李四");
        emp.put("age","28");
        emp.put("salary","5000.00");
        list.add(emp);
        return list;
    }
    //
    @RequestMapping(path = "/cookie/set", method = RequestMethod.GET)
    @ResponseBody
    public String setCookie(HttpServletResponse response){
        Cookie cookie =new Cookie("code", CommunityUtil.generateUUID());
        //设置范围
        cookie.setPath("/community/alpha");
        // 设置cookie的生存时间
        cookie.setMaxAge(60*10);
        // 发送cookie
        response.addCookie(cookie);
        return "setCookie";
    }

    @RequestMapping(path = "/cookie/get", method = RequestMethod.GET)
    @ResponseBody
    public String getCookie(@CookieValue("code") String code){
        System.out.println(code);
        return "getCookie";
    }

    // session示例
    @RequestMapping(path = "/session/set", method = RequestMethod.GET)
    @ResponseBody
    public String setSession(HttpSession session){
        session.setAttribute("id",1);
        session.setAttribute("name","anlei");
        return "setSession";
    }

    @RequestMapping(path = "/session/get", method = RequestMethod.GET)
    @ResponseBody
    public String getSession(HttpSession session){
        System.out.println(session.getAttribute("id"));
        System.out.println(session.getAttribute("name"));
        return "getSession";
    }

    //ajax 示例
    @RequestMapping(path = "/ajax", method = RequestMethod.POST)
    @ResponseBody
    public String testAjax(String name, int age){
        System.out.println(name);
        System.out.println(age);
        return CommunityUtil.getJSONString(0,"操作成功");
    }
}
