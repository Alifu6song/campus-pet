package com.campuspets.config;

import com.campuspets.domain.*;
import com.campuspets.repository.*;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final FosterRequestRepository fosterRequestRepository;
    private final AdoptionPostRepository adoptionPostRepository;
    private final KnowledgeArticleRepository articleRepository;

    public DataSeeder(UserRepository userRepository,
                      PetRepository petRepository,
                      FosterRequestRepository fosterRequestRepository,
                      AdoptionPostRepository adoptionPostRepository,
                      KnowledgeArticleRepository articleRepository) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.fosterRequestRepository = fosterRequestRepository;
        this.adoptionPostRepository = adoptionPostRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = createUser("admin", "admin123", "平台管理员", UserRole.ADMIN, "管理学院", "教师", "13000000000");
        User student = createUser("student01", "123456", "宋思畅", UserRole.STUDENT, "管理学院", "2023级", "13072783672");
        User helper = createUser("helper01", "123456", "齐偲", UserRole.STUDENT, "管理学院", "2023级", "15671676190");
        userRepository.save(admin);
        userRepository.save(student);
        userRepository.save(helper);

        Pet pet = new Pet();
        pet.setOwner(student);
        pet.setName("糯米");
        pet.setType("猫");
        pet.setBreed("中华田园猫");
        pet.setAge(2);
        pet.setPhotoUrl("https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=900&q=80");
        pet.setDescription("性格亲人，已完成基础免疫，寒假需要临时寄养。");
        pet.setVaccineStatus(VaccineStatus.COMPLETE);
        pet.setReviewStatus(ReviewStatus.APPROVED);
        petRepository.save(pet);

        Pet pendingPet = new Pet();
        pendingPet.setOwner(helper);
        pendingPet.setName("奶盖");
        pendingPet.setType("狗");
        pendingPet.setBreed("比熊");
        pendingPet.setAge(1);
        pendingPet.setPhotoUrl("https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=900&q=80");
        pendingPet.setDescription("待管理员审核的宠物档案，用于展示后台审核流程。");
        pendingPet.setVaccineStatus(VaccineStatus.PARTIAL);
        pendingPet.setReviewStatus(ReviewStatus.PENDING);
        petRepository.save(pendingPet);

        FosterRequest request = new FosterRequest();
        request.setPet(pet);
        request.setRequester(student);
        request.setStartDate(LocalDate.now().plusDays(7));
        request.setEndDate(LocalDate.now().plusDays(21));
        request.setLocation("黄家湖校区北苑");
        request.setRequirements("每日喂食两次，保持猫砂清洁，可提供猫粮和猫砂。");
        request.setStatus(ReviewStatus.APPROVED);
        fosterRequestRepository.save(request);

        AdoptionPost post = new AdoptionPost();
        post.setPublisher(helper);
        post.setTitle("图书馆附近橘猫寻找领养");
        post.setAnimalType("猫");
        post.setLocation("图书馆东侧草坪");
        post.setContact("helper01 / 15671676190");
        post.setPhotoUrl("https://images.unsplash.com/photo-1573865526739-10659fec78a5?auto=format&fit=crop&w=900&q=80");
        post.setDescription("亲人、健康状态良好，已由志愿者临时照看，希望寻找稳定领养人。");
        post.setStatus(ReviewStatus.APPROVED);
        adoptionPostRepository.save(post);

        articleRepository.save(article("假期寄养前需要准备什么", "寄养指南",
            "建议提前准备宠物档案、疫苗记录、日常饮食说明、应急联系人和常用药品。寄养双方应确认时间、地点、费用和突发情况处理方式。"));
        articleRepository.save(article("宿舍养宠风险与责任清单", "责任养宠",
            "宿舍空间有限，养宠需要考虑噪音、卫生、过敏、安全和校规约束。平台鼓励合规登记、科学照护和不弃养承诺。"));
        articleRepository.save(article("校园流浪动物救助流程", "公益领养",
            "发现疑似受伤或需要救助的动物时，先记录位置和状态，再联系志愿者或校内管理人员，避免盲目抓捕造成二次伤害。"));
    }

    private User createUser(String username, String password, String realName, UserRole role, String college, String grade, String phone) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRealName(realName);
        user.setRole(role);
        user.setCollege(college);
        user.setGrade(grade);
        user.setPhone(phone);
        return user;
    }

    private KnowledgeArticle article(String title, String category, String content) {
        KnowledgeArticle article = new KnowledgeArticle();
        article.setTitle(title);
        article.setCategory(category);
        article.setCoverUrl("https://images.unsplash.com/photo-1450778869180-41d0601e046e?auto=format&fit=crop&w=900&q=80");
        article.setContent(content);
        return article;
    }
}
