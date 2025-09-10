package com.example.escapegame;

import com.example.escapegame.entity.Item;
import com.example.escapegame.entity.Room;
import com.example.escapegame.repository.ItemRepository;
import com.example.escapegame.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.List;

@SpringBootApplication
public class EscapeApplication {
    public static void main(String[] args) {
        SpringApplication.run(EscapeApplication.class, args);
    }

    @Bean
    public CommandLineRunner loadData(RoomRepository roomRepo, ItemRepository itemRepo) {
        return args -> {
            if (roomRepo.count() > 0) return;

            // 1. 아이템 먼저 저장하여 id 값 확보
            Item key1 = itemRepo.save(new Item("열쇠 A", "key.svg"));
            key1.setObjectiveHint("이 열쇠는 지하실의 잠긴 문에 맞는 것 같다.");
            itemRepo.save(key1);

            Item battery = itemRepo.save(new Item("오래된 건전지", "battery.svg"));
            battery.setObjectiveHint("손전등에 넣으면 작동할 것 같다. 창고가 어두웠지...");
            itemRepo.save(battery);

            Item flashlight = itemRepo.save(new Item("손전등", "flashlight.svg"));
            flashlight.setObjectiveHint("건전지가 없다. 주방 환풍구에서 나온 건전지를 써보자.");
            itemRepo.save(flashlight);

            Item crowbar = itemRepo.save(new Item("지렛대", "crowbar.svg"));
            crowbar.setObjectiveHint("비밀통로의 낡은 바닥 판자를 뜯어낼 수 있을 것 같다.");
            itemRepo.save(crowbar);

            Item screwdriver = itemRepo.save(new Item("드라이버", "screwdriver.svg"));
            screwdriver.setObjectiveHint("주방에 있는 환풍구 덮개를 열 수 있을지도 모른다.");
            itemRepo.save(screwdriver);

            // 2. 방 생성
            Room lab = roomRepo.save(new Room("연구실", "차가운 바닥... 굳게 잠긴 문... 탈출해야 한다."));
            Room hallway = roomRepo.save(new Room("복도", "남쪽에는 연구실이, 북쪽과 동쪽, 서쪽에도 문이 있다."));
            Room kitchen = roomRepo.save(new Room("주방", "오래된 조리 기구들이 널려있다."));
            Room library = roomRepo.save(new Room("서재", "수많은 책들... 단서가 있을지도 모른다."));
            Room bedroom = roomRepo.save(new Room("침실", "누군가 생활했던 흔적이 남아있다."));
            Room storage = roomRepo.save(new Room("창고", "손전등 없이는 아무것도 보이지 않는다."));
            Room secretPassage = roomRepo.save(new Room("비밀통로", "창고의 선반 뒤에 숨겨진 통로다."));
            Room basement = roomRepo.save(new Room("지하실", "축축하고 어두운 지하실. 동쪽 문은 열쇠로 잠겨있다."));
            Room powerRoom = roomRepo.save(new Room("동력실", "거대한 비상 동력 장치가 보인다."));
            Room exit = roomRepo.save(new Room("탈출", "마침내 탈출에 성공했다!"));

            // 3. 방 연결정보(출구 정보) 세팅
            lab.setNorthExitToRoomId(hallway.getId());
            hallway.setSouthExitToRoomId(lab.getId());
            hallway.setNorthExitToRoomId(bedroom.getId());
            bedroom.setSouthExitToRoomId(hallway.getId());
            hallway.setEastExitToRoomId(kitchen.getId());
            kitchen.setWestExitToRoomId(hallway.getId());
            bedroom.setWestExitToRoomId(storage.getId());
            storage.setEastExitToRoomId(bedroom.getId());
            bedroom.setEastExitToRoomId(library.getId());
            library.setWestExitToRoomId(bedroom.getId());
            storage.setSouthExitToRoomId(secretPassage.getId());
            secretPassage.setNorthExitToRoomId(storage.getId());
            secretPassage.setSouthExitToRoomId(basement.getId());
            basement.setNorthExitToRoomId(secretPassage.getId());
            basement.setEastExitToRoomId(powerRoom.getId());
            powerRoom.setWestExitToRoomId(basement.getId());
            powerRoom.setEastExitToRoomId(exit.getId());
            exit.setEndingRoom(true);
            roomRepo.saveAll(List.of(lab, hallway, kitchen, library, bedroom, storage, secretPassage, basement, powerRoom, exit));

            // 4. 방의 아이템 세팅(모든 아이템은 .setRoom() 필수!)
            Item desk = new Item();
            desk.setName("낡은 책상");
            desk.setImageName("desk.svg");
            desk.setPosX(100); desk.setPosY(150);
            desk.setRoom(lab);
            desk.setContainsItemId(key1.getId());
            desk.setObjectiveHint("낡은 책상 서랍에서 열쇠를 하나 찾았다. 지하실에서 쓸 수 있을까?");
            itemRepo.save(desk);
            itemRepo.save(new Item("복도로 가는 문", "door.svg", 350, 0, lab, lab.getNorthExitToRoomId()));

            Item hall_screwdriver = new Item();
            hall_screwdriver.setName("드라이버");
            hall_screwdriver.setImageName("screwdriver.svg");
            hall_screwdriver.setPosX(600); hall_screwdriver.setPosY(400); hall_screwdriver.setRoom(hallway);
            hall_screwdriver.setContainsItemId(screwdriver.getId());
            hall_screwdriver.setObjectiveHint("드라이버를 주웠다. 이걸로 나사를 풀 수 있는 곳을 찾아보자.");
            itemRepo.save(hall_screwdriver);
            itemRepo.save(new Item("연구실로 가는 문", "door.svg", 350, 520, hallway, hallway.getSouthExitToRoomId()));
            itemRepo.save(new Item("침실로 가는 문", "door.svg", 350, 0, hallway, hallway.getNorthExitToRoomId()));
            itemRepo.save(new Item("주방으로 가는 문", "door.svg", 720, 250, hallway, hallway.getEastExitToRoomId()));

            Item vent = new Item();
            vent.setName("환풍구");
            vent.setImageName("vent.svg");
            vent.setPosX(100); vent.setPosY(100); vent.setRoom(kitchen);
            vent.setRequiredItemName("드라이버");
            vent.setContainsItemId(battery.getId());
            vent.setObjectiveHint("환풍구 덮개를 여니 건전지가 나왔다. 손전등에 필요할 것 같다.");
            itemRepo.save(vent);
            itemRepo.save(new Item("복도로 가는 문", "door.svg", 0, 250, kitchen, kitchen.getWestExitToRoomId()));

            Item oldBook = new Item("오래된 책", "book.svg", 500, 150, library, "'조지 오웰'의 책이다. 책갈피에 라고 적혀있다.");
            oldBook.setObjectiveHint("책에서 '4885'라는 숫자를 봤다. 침실에 있던 금고의 비밀번호일까?");
            oldBook.setRoom(library);
            itemRepo.save(oldBook);
            itemRepo.save(new Item("침실로 가는 문", "door.svg", 0, 250, library, library.getWestExitToRoomId()));

            Item safe = new Item();
            safe.setName("금고");
            safe.setImageName("safe.svg");
            safe.setPosX(680); safe.setPosY(150); safe.setRoom(bedroom);
            safe.setDescription("단단한 금고다. 비밀번호가 필요한 것 같다.");
            safe.setPassword("4885");
            safe.setContainsItemId(flashlight.getId());
            safe.setObjectiveHint("금고에서 손전등을 얻었다! 어두운 창고를 탐색할 수 있겠다.");
            itemRepo.save(safe);
            itemRepo.save(new Item("복도로 가는 문", "door.svg", 350, 520, bedroom, bedroom.getSouthExitToRoomId()));
            itemRepo.save(new Item("서재로 가는 문", "door.svg", 720, 250, bedroom, bedroom.getEastExitToRoomId()));
            itemRepo.save(new Item("창고로 가는 문", "door.svg", 0, 250, bedroom, bedroom.getWestExitToRoomId()));

            Item shelf = new Item();
            shelf.setName("선반");
            shelf.setImageName("desk.svg");
            shelf.setPosX(200); shelf.setPosY(200); shelf.setRoom(storage);
            shelf.setDescription("어두워서 잘 보이지 않는다.");
            shelf.setRequiredItemName("손전등"); shelf.setRequiredItemName2("오래된 건전지");
            shelf.setContainsItemId(crowbar.getId());
            shelf.setObjectiveHint("손전등으로 선반을 비추니 지렛대가 보였다. 이걸로 무언가를 부술 수 있을지도 모른다.");
            itemRepo.save(shelf);
            itemRepo.save(new Item("침실로 가는 문", "door.svg", 720, 250, storage, storage.getEastExitToRoomId()));
            itemRepo.save(new Item("비밀통로로 가는 문", "door.svg", 350, 520, storage, storage.getSouthExitToRoomId()));

            Item floorboard = new Item();
            floorboard.setName("바닥 판자");
            floorboard.setImageName("desk.svg");
            floorboard.setPosX(350); floorboard.setPosY(300); floorboard.setRoom(secretPassage);
            floorboard.setRequiredItemName("지렛대");
            floorboard.setTargetRoomId(secretPassage.getSouthExitToRoomId());
            floorboard.setObjectiveHint("지렛대로 바닥 판자를 뜯어내니 아래로 내려가는 길이 나타났다.");
            itemRepo.save(floorboard);
            itemRepo.save(new Item("창고로 가는 문", "door.svg", 350, 0, secretPassage, secretPassage.getNorthExitToRoomId()));

            Item basementDoor = new Item();
            basementDoor.setName("잠긴 동쪽 문");
            basementDoor.setImageName("locked-door.svg");
            basementDoor.setPosX(720); basementDoor.setPosY(250); basementDoor.setRoom(basement);
            basementDoor.setRequiredItemName("열쇠 A");
            basementDoor.setTargetRoomId(basement.getEastExitToRoomId());
            basementDoor.setObjectiveHint("연구실에서 얻은 열쇠로 문을 열었다. 동력실인 것 같다.");
            itemRepo.save(basementDoor);
            itemRepo.save(new Item("비밀통로로 가는 사다리", "door.svg", 350, 0, basement, basement.getNorthExitToRoomId()));

            Item powerLever = new Item();
            powerLever.setName("비상 동력 레버");
            powerLever.setImageName("lever.svg");
            powerLever.setPosX(350); powerLever.setPosY(250); powerLever.setRoom(powerRoom);
            powerLever.setTargetRoomId(powerRoom.getEastExitToRoomId());
            powerLever.setObjectiveHint("레버를 내리자 동쪽에서 거대한 문이 열리는 소리가 들렸다. 저곳이 출구다!");
            itemRepo.save(powerLever);
            itemRepo.save(new Item("지하실로 가는 문", "door.svg", 0, 250, powerRoom, powerRoom.getWestExitToRoomId()));
        };
    }
}
