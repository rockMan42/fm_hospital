package com.hospital.hms.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.hospital.hms.dao.DoctorWorkPlanDao;
import com.hospital.hms.dao.DoctorWorkPlanScheduleDao;
import com.hospital.hms.exception.HMSErrorCode;
import com.hospital.hms.pojo.DoctorWorkPlan;
import com.hospital.hms.pojo.DoctorWorkPlanSchedule;
import com.hospital.hms.service.DoctorWorkPlanScheduleService;
import com.hospital.hms.service.DoctorWorkPlanService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static cn.hutool.core.util.NumberUtil.add;

@Slf4j
@Service
public class DoctorWorkPlanServiceImpl implements DoctorWorkPlanService {

    @Autowired
    private DoctorWorkPlanDao doctorWorkPlanDao;

    @Autowired
    private DoctorWorkPlanScheduleService doctorWorkPlanScheduleService;

    @Transactional
    @Override
    public String insert(Map map) {
        try {
            Integer id = doctorWorkPlanDao.checkDoctorWorkPlanForDay(map);
            //id不等于空说明该医生在当天有出诊计划
            if (id != null) {
                log.info("该医生已存在出诊计划");
                return HMSErrorCode.EXIST_DOCTOR_WORK_PLAN.getMessage().toString();
            }

            //将map转换为DoctorWorkPlan对象
            DoctorWorkPlan doctorWorkPlan = BeanUtil.toBean(map, DoctorWorkPlan.class);
            //因为属性名不通赋值不上 所以手动将map中的totalMaximum属性赋给DoctorWorkPlan对象的maximum属性
            //先将里面的属性值取出来转化成字符串后再转化成int类型
            int maximum = Integer.parseInt(map.get("totalMaximum").toString());
            //最后将maximum属性赋给DoctorWorkPlan对象
            doctorWorkPlan.setMaximum(maximum);
            //将DoctorWorkPlan对象插入到数据库中
            doctorWorkPlanDao.insertDoctorWorkPlan(doctorWorkPlan);
            log.info("添加医生出诊计划成功");

            //下面添加医生的出诊段表
            //先获取要插入到的DoctorWorkPlanSchedule对象的属性值 三个 slot maximum id
            int maximumForSchedule = Integer.parseInt(map.get("slotMaximum").toString());
            Integer[] slots = (Integer[]) map.get("slots");
            Integer workPlanId = doctorWorkPlan.getId();

            //创建一个list集合存放一条条DoctorWorkPlanSchedule对象 用来批量插入
            ArrayList<DoctorWorkPlanSchedule> lists = new ArrayList<>();
            //循环遍历插入的slot
            for (Integer slot : slots) {

                DoctorWorkPlanSchedule entity = BeanUtil.toBean(map, DoctorWorkPlanSchedule.class);
                entity.setSlot(slot);
                entity.setMaximum(maximumForSchedule);
                entity.setWorkPlanId(workPlanId);

                lists.add(entity);
            }
            doctorWorkPlanScheduleService.insert(lists);

            return "添加完成";
        } catch (NumberFormatException e) {
            log.info("插入医生出诊计划或者时间段出现异常");
            throw new RuntimeException(e);
        }
    }

    // 查询医生出诊计划
    @Override
    public JSONArray selectWorkPlanByTime(Map map, ArrayList<String> dateList) {
        ArrayList<Map> list = doctorWorkPlanDao.selectWorkPlanByTime(map);

        //构建临时结果(后续会有更改)
        Map<Integer, HashMap> tempResult = new HashMap<>();
        /**
         *
         * 选择日期：2025-02-13
         * list 数据如下：
         [
         {"date": "2025-02-13", "deptName": "口腔科", "workPlanId": 119, "deptSubId": 1, "doctorName": "韩倩倩", "deptSubName": "口腔颌面外科"},
         {"date": "2025-02-13", "deptName": "口腔科", "workPlanId": 126, "deptSubId": 1, "doctorName": "赵六", "deptSubName": "口腔颌面外科"},
         {"date": "2025-02-14", "deptName": "口腔科", "workPlanId": 127, "deptSubId": 1, "doctorName": "赵六", "deptSubName": "口腔颌面外科"},
         ]
         *
         * */
        //对查询到的内容遍历(上面的内容) 遍历进行构造结果
        for (Map params : list) {

            //获取当前记录的所有信息
            String deptName = (String) params.get("deptName");
            String doctorName = (String) params.get("doctorName");
            String deptSubName = (String) params.get("deptSubName");
            Integer deptSubId = (Integer) params.get("deptSubId");
            String date = MapUtil.getStr(params, "date");

            //判断当前诊室id判断是否已经存在
            //如果不存在则创建一个(初始化) 把参数放到里面 最后再添加到结果(tempResult)中
            //构建好的结果
            /**
             * tempResult = >
             * {
             *   "1": {
             *     "deptName": "口腔科",
             *     "deptSubId": 1,
             *     "deptSubName": "口腔颌面外科",
             *     "plan": {
             *       "2025-02-13": ["韩倩倩", "赵六", "李雨萌"],
             *       "2025-02-14": ["赵六", "韩倩倩"],
             *       "2025-02-15": ["韩倩倩"]
             *     }
             *   },
             *   "2": {
             *     "deptName": "口腔科",
             *     "deptSubId": 2,
             *     "deptSubName": "口腔颌面内科",
             *     "plan": {
             *       "2025-02-13": ["李雨萌"]
             *     }
             *   },
             *   "26": {
             *     "deptName": "肿瘤科",
             *     "deptSubId": 26,
             *     "deptSubName": "肿瘤科门诊",
             *     "plan": {
             *       "2025-02-13": ["周嘉欣"]
             *     }
             *   }
             * }
             *
             *
             * */
            if (!tempResult.containsKey(deptSubId)) {
                //不存在诊室则创建一个 构造结果
                HashMap<Object, Object> tempMap = new HashMap<>() {{
                    put("deptName", deptName);//科室名称
                    put("doctorName", doctorName);//医生名称
                    put("deptSubName", deptSubName);//诊室名称
                    put("deptSubId", deptSubId);//诊室id
                    put("plan", new LinkedHashMap<>() {{ //计划
                        put(date,new ArrayList(){{ //新特性写法
                            add(doctorName);
                        }});
                    }});
                }};
                tempResult.put(deptSubId, tempMap); //诊室id作为键 添加一个map对象作为值
            } else {
                //存在诊室则把医生名称添加到计划中(医生所在日期计划)
                HashMap workPlan = tempResult.get(deptSubId); //这里的 tempResult.get("deptSubId");会发生空指针异常 根据诊所id取 不是deptSubId  诊所id上面已经有判断
                                                              //如果我去tempResult.get(1)，就会获取Key为1的这里面的值 key=1 的值就是这个map对象

                //获取计划
                LinkedHashMap plan = (LinkedHashMap) workPlan.get("plan");

                //判断当前日期是否存在 若不存在 则创建一个新日期 否则直接添加到计划中
                if (!plan.containsKey(date)) {
                    plan.put(date, new ArrayList<>());
                }

                //添加医生名称
                ArrayList doctors = (ArrayList) plan.get(date);
                doctors.add(doctorName);
            }
        }
            //将临时结果中的日期补全 没有医生则添加一个空字符串(空容器)
            //结果如下
            /**
             * 确保dateList中的所有日期都存在于每个deptSubId的计划中
             * {
             *   "1": {
             *     "deptName": "口腔科",
             *     "deptSubId": 1,
             *     "deptSubName": "口腔颌面外科",
             *     "plan": {
             *       "2025-02-13": ["韩倩倩", "赵六", "李雨萌"],
             *       "2025-02-14": ["赵六", "韩倩倩"],
             *       "2025-02-15": ["韩倩倩"],
             *       "2025-02-16": [],
             *       "2025-02-17": [],
             *       "2025-02-18": [],
             *       "2025-02-19": [],
             *       "2025-02-20": []
             *     }
             *   },
             *   "2": {
             *     "deptName": "口腔科",
             *     "deptSubId": 2,
             *     "deptSubName": "口腔颌面内科",
             *     "plan": {
             *       "2025-02-13": ["李雨萌"],
             *       "2025-02-14": [],
             *       "2025-02-15": [],
             *       "2025-02-16": [],
             *       "2025-02-17": [],
             *       "2025-02-18": [],
             *       "2025-02-19": [],
             *       "2025-02-20": []
             *     }
             *   },
             *   "26": {
             *     "deptName": "肿瘤科",
             *     "deptSubId": 26,
             *     "deptSubName": "肿瘤科门诊",
             *     "plan": {
             *       "2025-02-13": ["周嘉欣"],
             *       "2025-02-14": [],
             *       "2025-02-15": [],
             *       "2025-02-16": [],
             *       "2025-02-17": [],
             *       "2025-02-18": [],
             *       "2025-02-19": [],
             *       "2025-02-20": []
             *     }
             *   }
             * }
             *
             * */
            tempResult.values().forEach(m ->{
                /**
                 *     "plan": {
                 *       "2025-02-13": ["韩倩倩", "赵六", "李雨萌"],
                 *       "2025-02-14": ["赵六", "韩倩倩"],
                 *       "2025-02-15": ["韩倩倩"]
                 *     }
                 *
                 * */
                LinkedHashMap plan = (LinkedHashMap) m.get("plan");
                /**
                 * "plan": {
                 *          *       "2025-02-13": ["韩倩倩", "赵六", "李雨萌"],
                 *          *       "2025-02-14": ["赵六", "韩倩倩"],
                 *          *       "2025-02-15": ["韩倩倩"],
                 *          *       "2025-02-16": [],
                 *          *       "2025-02-17": [],
                 *          *       "2025-02-18": [],
                 *          *       "2025-02-19": [],
                 *          *       "2025-02-20": []
                 *          *     }
                 * */
                dateList.forEach(d -> plan.putIfAbsent(d, new ArrayList<>())); //如果日期不存在则添加一个空容器 如果d在plan中则不添加 否则添加
            });

        
        //对结果进行排序 利用treeMap
        //m:相当于map
        tempResult.values().forEach(m -> {
            /**
             * 排序前的结果：
             * "plan": {
             *          *       "2025-02-17": [],
             *          *       "2025-02-16": [],
             *          *     }
             * */
            TreeMap<Object, Object> sortedPlan = new TreeMap<>((d1, d2) -> new DateTime(d1).isAfter(new DateTime(d2)) ? 1 : -1); //排序规则
            LinkedHashMap plan = (LinkedHashMap) m.get("plan"); //获取计划
            /**
             * 排序后的结果：
             * "plan": {
             *          *       "2025-02-16": [],
             *          *       "2025-02-17": [],
             *          *     }
             * */
            sortedPlan.putAll(plan); //把计划放入规则中进行排序

            // 替换原有的计划结构，转换为List<Map>格式
            m.replace("plan", new ArrayList<>());
            //构造最终结果 把日期和医生名称以键值对形式添加到plan中
            sortedPlan.forEach((date, doctors) ->{
                ((ArrayList)m.get("plan")).add(new HashMap<>(){{
                    put("date", date);
                    put("doctors", doctors);
                }});
/*                ArrayList al = (ArrayList) m.get("plan");
                al.add(new HashMap(){{
                    put("date", date);
                    put("doctors", doctors);
                }});*/
            });
        });

        //// 将最终结果转换为JSONArray并返回，只需要返回值就可以了(细心 不要丢三落四)
        return JSONUtil.parseArray(tempResult.values()); //这里需要转换的是tempResult.values() 不是tempResult
    }

}
