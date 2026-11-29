package data;

import domain.BasicPlan;
import domain.Gym;
import domain.Member;
import domain.Membership;
import domain.PaymentMethod;
import domain.PremiumPlan;
import domain.Trainer;
import java.time.LocalDate;

public class SampleData {


    public static Gym create() {
        LocalDate today = LocalDate.now();
        Gym gym = new Gym("PowerFit Gym");

        gym.addPlan(new BasicPlan("BASIC30", "Basic Monthly", 30, 100000));
        gym.addPlan(new PremiumPlan("PREMIUM30", "Premium Monthly", 30, 150000, 50000));
        gym.addPlan(new BasicPlan("BASIC90", "Basic 3 MONTHS", 90, 300000));

        gym.registerTrainer(new Trainer("T1", "80123456", "Andres", "Molina",
                "andres@gmail.com",  10));
        gym.registerTrainer(new Trainer("T2", "80234567", "Camila", "Rojas",
                "camila@gmail.com", 5));

        
        Member carlos = addMember(gym, "M001", "1012345678", "Carlos", "Ramirez", "carlos@mail.com");
        sellAndPay(gym, carlos, "BASIC30", today.minusDays(35), PaymentMethod.CASH);
      

       
        Member ana = addMember(gym, "M002", "1023456789", "Ana", "Torres", "ana@mail.com");
        sellAndPay(gym, ana, "PREMIUM30", today.minusDays(20), PaymentMethod.CARD);
        gym.assignTrainer(ana.getId(), "T1", today.minusDays(19));
        
        Member luis = addMember(gym, "M003", "1034567890", "Luis", "Gomez", "luis@mail.com");
        sellAndPay(gym, luis, "BASIC30", today.minusDays(25), PaymentMethod.TRANSFER);
        
     
        Member maria = addMember(gym, "M004", "1045678901", "Maria", "Lopez", "maria@mail.com");
        sellAndPay(gym, maria, "BASIC90", today.minusDays(40), PaymentMethod.CARD);
        

        addMember(gym, "M005", "1090123456", "Valentina", "Ruiz", "valentina@mail.com");

        
        gym.checkIn(carlos.getId(), today.minusDays(1).atTime(18, 30));
        return gym;
    }

  
    private static Member addMember(Gym gym, String id, String document, String firstName, String lastName,
        String email) {
                Member m = new Member(id, document, firstName, lastName, email, LocalDate.now().minusDays(60));
                gym.registerMember(m);
        return m;
        }

    private static Membership sellAndPay(Gym gym, Member m, String planCode, LocalDate start, PaymentMethod method) {
         Membership ms = gym.sellMembership(m.getId(), planCode, start);
        gym.registerPayment(ms.getId(), ms.getPriceAtPurchase(), method, start);
        return ms;
        }
}