import java.util.Random;
import java.util.Scanner;

// ==================== 사용자 정의 예외 ====================
// Exception 클래스를 상속받음.
// 메뉴 화면에서 1 2 3 이 아닌 다른 선택지를 입력했을때 받는 예외 클래스
class InvalidChoiceException extends Exception {
    // 오류 메세지를 받는 생성자
    public InvalidChoiceException(String message) {
        super(message);
    }
}

// ==================== 인터페이스 ====================
// 증강이 언제 발동할지 정해두는 인터페이스.
// Augment 클래스가 이거 구현(implements)해서 씀
interface Augmentable {
    void onAcquire(GameManager gm, Player owner);  // 증강 얻자마자 불리는 메서드
    void onRemove(GameManager gm, Player owner);  // 증강 없어질때 불리는 메서드 (도박꾼으로 바뀔때)
    int getBonusDamage(GameManager gm, Player owner, Player target);  // 상대한테 실탄 쏠때 데미지 얼마나 더할지 알려주는 메서드
    boolean blockDamage(GameManager gm, Player owner);  // 상대 실탄 막았으면 true 주는 메서드
    void onBlankToOpponent(GameManager gm, Player owner);  // 상대한테 가짜탄 쐈을때 불리는 메서드
    void onLiveToOpponent(GameManager gm, Player owner);  // 상대한테 실탄 쏘고 나서 불리는 메서드 (1회 효과 쓸때 씀)
    void onSelfLiveHit(GameManager gm, Player owner);  // 나한테 쏜 실탄 맞고 살아있을때 불리는 메서드
    boolean tryRevive(GameManager gm, Player owner);  // HP 0 됐을때 불림. 부활하면 true
    void onReload(GameManager gm, Player owner);  // 재장전하고 새 라운드 시작할때 불리는 메서드
    boolean isInstantWin(GameManager gm, Player owner);  // 실탄 맞혔을때 바로 이기는 조건이면 true
}

// ==================== 증강 부모 클래스 ====================
// Augmentable 인터페이스를 구현함.
// 증강 15개 전부의 부모 클래스 (추상 클래스)
// 이름, 티어, 설명 같은 공통 정보 들고 있음
abstract class Augment implements Augmentable {
    private int id;  // 증강 번호 (private이라 밖에서 못 건드림)
    private String name;  // 증강 이름
    private int tier;  // 증강 티어 1~3, 높을수록 잘 안 나옴
    private String description;  // 증강 설명
    private boolean oneTime;  // 한 번만 쓰는 증강인지
    private boolean instant;  // 얻자마자 바로 쓰고 없어지는 증강인지
    private boolean used;  // 1회 증강 이미 썼는지

    // 증강 정보 6개 받아서 필드에 넣어주는 생성자
    // 처음엔 안 쓴 상태(used = false)
    public Augment(int id, String name, int tier, String description, boolean oneTime, boolean instant) {
        this.id = id;
        this.name = name;
        this.tier = tier;
        this.description = description;
        this.oneTime = oneTime;
        this.instant = instant;
        this.used = false;
    }

    public int getId() { return id; }  // 증강 번호 꺼내주는 getter
    public String getName() { return name; }  // 증강 이름 꺼내주는 getter
    public int getTier() { return tier; }  // 증강 티어 꺼내주는 getter
    public String getDescription() { return description; }  // 증강 설명 꺼내주는 getter
    public boolean isOneTime() { return oneTime; }  // 1회 증강인지 알려주는 getter
    public boolean isInstant() { return instant; }  // 즉시 발동 증강인지 알려주는 getter
    public boolean isUsed() { return used; }  // 이미 썼는지 알려주는 getter

    // 1회 증강 썼다고 체크하고, 플레이어한테도 썼다고 기록함
    // 자식 클래스만 쓰라고 protected
    protected void markUsed(Player owner) {
        used = true;
        owner.markConsumed(id);
    }

    // 아직 쓸 수 있으면 true (1회 증강 이미 썼으면 false)
    protected boolean isAvailable() {
        return !(oneTime && used);
    }

    // 기본은 아무것도 안 함.
    // 필요한 증강만 오버라이딩해서 씀
    @Override public void onAcquire(GameManager gm, Player owner) { }
    @Override public void onRemove(GameManager gm, Player owner) { }  // 기본은 아무것도 안 함. 피의 대가가 오버라이딩함
    // 기본 추가 데미지 0.
    // 데미지 올려주는 증강들이 오버라이딩함
    @Override public int getBonusDamage(GameManager gm, Player owner, Player target) { return 0; }
    @Override public boolean blockDamage(GameManager gm, Player owner) { return false; }  // 기본은 못 막음(false). 천상의 보호막이 오버라이딩함
    @Override public void onBlankToOpponent(GameManager gm, Player owner) { }  // 기본은 아무것도 안 함. 실수가 오버라이딩함
    @Override public void onLiveToOpponent(GameManager gm, Player owner) { }  // 기본은 아무것도 안 함. 실수가 오버라이딩함
    @Override public void onSelfLiveHit(GameManager gm, Player owner) { }  // 기본은 아무것도 안 함. 보험이 오버라이딩함
    @Override public boolean tryRevive(GameManager gm, Player owner) { return false; }  // 기본은 부활 안 함(false). 부활이 오버라이딩함
    @Override public void onReload(GameManager gm, Player owner) { }  // 기본은 아무것도 안 함. 리로딩!이 오버라이딩함
    @Override public boolean isInstantWin(GameManager gm, Player owner) { return false; }  // 기본은 즉시 승리 아님(false). 마지막 탄환이 오버라이딩함

    // Object의 toString 오버라이딩함.
    // "이름 [티어n]" 으로 보여주고 다 쓴 1회 증강이면 (사용됨) 붙임
    @Override
    public String toString() {
        String text = name + " [티어" + tier + "]";
        // 1회 증강인데 이미 썼으면 (사용됨) 붙임
        if (oneTime && used) {
            text += " (사용됨)";
        }
        return text;
    }
}

// ==================== 티어1 증강 ====================
// Augment 클래스를 상속받음.
// 티어1 '긴급 치료' 증강. 얻자마자 HP 1 채워줌
class EmergencyHeal extends Augment {
    // 부모 생성자 불러서 긴급 치료 정보 넘김
    // 1회 + 즉시 발동 증강으로 설정
    public EmergencyHeal() {
        super(AugmentManager.EMERGENCY_HEAL, "긴급 치료", 1,
              "획득 즉시 HP를 1 회복합니다. (최대 HP 초과 불가)", true, true);
    }

    // onAcquire 오버라이딩함.
    // 얻자마자 HP 1 회복하고 얼마나 찼는지 출력
    @Override
    public void onAcquire(GameManager gm, Player owner) {
        int healed = owner.heal(1);
        System.out.println("  >> [긴급 치료] " + owner.getName() + "의 HP가 " + healed + " 회복되었습니다.");
    }
}

// Augment 클래스를 상속받음.
// 티어1 '단 하나' 증강. 증강이 이거 하나뿐이면 데미지 +1
class OnlyOne extends Augment {
    // 부모 생성자 불러서 단 하나 정보 넘김
    public OnlyOne() {
        super(AugmentManager.ONLY_ONE, "단 하나", 1,
              "보유 증강이 이 증강 하나라면 실탄의 데미지가 1 증가합니다.", false, false);
    }

    // getBonusDamage 오버라이딩함.
    // 가진 증강이 1개면 1, 아니면 0
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return owner.getAugmentCount() == 1 ? 1 : 0;
    }
}

// Augment 클래스를 상속받음.
// 티어1 '실수' 증강. 상대한테 가짜탄 쏘면 다음 실탄 데미지 +1 (1회)
class Mistake extends Augment {
    private boolean armed;  // 효과 대기중인지 저장하는 변수

    // 부모 생성자 불러서 실수 정보 넘기고, 처음엔 대기 안 함(false)
    public Mistake() {
        super(AugmentManager.MISTAKE, "실수", 1,
              "상대에게 가짜탄을 쐈다면 상대에게 쏘는 다음 실탄의 데미지가 1 증가합니다. (1회 발동)", true, false);
        this.armed = false;
    }

    // onBlankToOpponent 오버라이딩함.
    // 상대한테 가짜탄 쏘면 효과 대기 상태로 바꿈
    @Override
    public void onBlankToOpponent(GameManager gm, Player owner) {
        // 아직 안 썼고 대기중 아닐때만 대기로 바꿈
        if (isAvailable() && !armed) {
            armed = true;
            System.out.println("  >> [실수] 다음 실탄의 데미지가 1 증가합니다!");
        }
    }

    // getBonusDamage 오버라이딩함.
    // 대기중이면 데미지 +1
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return (isAvailable() && armed) ? 1 : 0;
    }

    // onLiveToOpponent 오버라이딩함.
    // 실탄 쏘고 나면 대기 풀고 썼다고 체크
    @Override
    public void onLiveToOpponent(GameManager gm, Player owner) {
        // 대기중이었으면 대기 풀고 1회 사용 처리
        if (isAvailable() && armed) {
            armed = false;
            markUsed(owner);
        }
    }
}

// Augment 클래스를 상속받음.
// 티어1 '리로딩!' 증강. 재장전할때 HP 1 회복 (1회)
class Reloading extends Augment {
    // 부모 생성자 불러서 리로딩! 정보 넘김 (1회 증강)
    public Reloading() {
        super(AugmentManager.RELOADING, "리로딩!", 1,
              "탄환을 다 써서 다음 라운드가 되면 HP를 1 회복합니다. (1회 발동)", true, false);
    }

    // onReload 오버라이딩함.
    // 새 라운드 되면 HP 1 회복하고 썼다고 체크
    @Override
    public void onReload(GameManager gm, Player owner) {
        // 아직 안 썼을때만 회복
        if (isAvailable()) {
            int healed = owner.heal(1);
            markUsed(owner);
            System.out.println("  >> [리로딩!] " + owner.getName() + "의 HP가 " + healed + " 회복되었습니다.");
        }
    }
}

// Augment 클래스를 상속받음.
// 티어1 '슬로우 스타터' 증강. 3라운드부터 데미지 +2
class SlowStarter extends Augment {
    // 부모 생성자 불러서 슬로우 스타터 정보 넘김
    public SlowStarter() {
        super(AugmentManager.SLOW_STARTER, "슬로우 스타터", 1,
              "3라운드부터 실탄의 데미지가 2 증가합니다.", false, false);
    }

    // getBonusDamage 오버라이딩함.
    // 3라운드 이상이면 2, 아니면 0
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return gm.getRound() >= 3 ? 2 : 0;
    }
}

// ==================== 티어2 증강 ====================
// Augment 클래스를 상속받음.
// 티어2 '약자멸시' 증강. 내 HP가 상대보다 높으면 데미지 +1
class BullyTheWeak extends Augment {
    // 부모 생성자 불러서 약자멸시 정보 넘김
    public BullyTheWeak() {
        super(AugmentManager.BULLY_THE_WEAK, "약자멸시", 2,
              "상대보다 자신의 HP가 높을 경우 실탄의 데미지가 1 증가합니다.", false, false);
    }

    // getBonusDamage 오버라이딩함.
    // 내 HP가 더 높으면 1, 아니면 0
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return owner.getHp() > target.getHp() ? 1 : 0;
    }
}

// Augment 클래스를 상속받음.
// 티어2 '피의 대가' 증강. 최대 HP 1 깎는 대신 데미지 +1
class BloodPrice extends Augment {
    // 부모 생성자 불러서 피의 대가 정보 넘김
    public BloodPrice() {
        super(AugmentManager.BLOOD_PRICE, "피의 대가", 2,
              "최대 HP가 1 줄어드는 대신 실탄의 데미지가 1 증가합니다.", false, false);
    }

    // onAcquire 오버라이딩함.
    // 얻자마자 최대 HP 1 깎음
    @Override
    public void onAcquire(GameManager gm, Player owner) {
        owner.changeMaxHp(-1);
        System.out.println("  >> [피의 대가] " + owner.getName() + "의 최대 HP가 " + owner.getMaxHp() + "(으)로 줄었습니다.");
    }

    // onRemove 오버라이딩함.
    // 증강 없어지면 깎았던 최대 HP 다시 돌려놓음
    @Override
    public void onRemove(GameManager gm, Player owner) {
        owner.changeMaxHp(1);
    }

    // getBonusDamage 오버라이딩함.
    // 무조건 데미지 +1
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return 1;
    }
}

// Augment 클래스를 상속받음.
// 티어2 '추가 공격' 증강. 추가턴에 쏜 실탄 데미지 +1
class ExtraAttack extends Augment {
    // 부모 생성자 불러서 추가 공격 정보 넘김
    public ExtraAttack() {
        super(AugmentManager.EXTRA_ATTACK, "추가 공격", 2,
              "추가턴 중에 쏜 실탄의 데미지가 1 증가합니다.", false, false);
    }

    // getBonusDamage 오버라이딩함.
    // 지금 추가턴이면 1, 아니면 0
    @Override
    public int getBonusDamage(GameManager gm, Player owner, Player target) {
        return gm.isExtraTurnNow() ? 1 : 0;
    }
}

// Augment 클래스를 상속받음.
// 티어2 '천상의 보호막' 증강. 상대 실탄 한 번 막아줌
class DivineShield extends Augment {
    // 부모 생성자 불러서 보호막 정보 넘김 (1회 증강)
    public DivineShield() {
        super(AugmentManager.DIVINE_SHIELD, "천상의 보호막", 2,
              "상대가 쏜 실탄의 피해를 1회 막습니다. (1회 발동)", true, false);
    }

    // blockDamage 오버라이딩함.
    // 안 썼으면 썼다고 체크하고 true(막음), 썼으면 false
    @Override
    public boolean blockDamage(GameManager gm, Player owner) {
        // 아직 안 썼을때만 막음
        if (isAvailable()) {
            markUsed(owner);
            System.out.println("  >> [천상의 보호막] " + owner.getName() + "이(가) 피해를 막았습니다!");
            return true;
        }
        return false;
    }
}

// Augment 클래스를 상속받음.
// 티어2 '보험' 증강. 나한테 쏜 실탄 맞으면 HP 1 회복
class Insurance extends Augment {
    // 부모 생성자 불러서 보험 정보 넘김
    public Insurance() {
        super(AugmentManager.INSURANCE, "보험", 2,
              "자신에게 쏜 실탄에 맞으면 HP를 1 회복합니다. (HP가 0이 되면 발동 안 함)", false, false);
    }

    // onSelfLiveHit 오버라이딩함.
    // 자해 실탄 맞고 살아있으면 HP 1 회복
    @Override
    public void onSelfLiveHit(GameManager gm, Player owner) {
        int healed = owner.heal(1);
        System.out.println("  >> [보험] " + owner.getName() + "의 HP가 " + healed + " 회복되었습니다.");
    }
}

// ==================== 티어3 증강 ====================
// Augment 클래스를 상속받음.
// 티어3 '부활' 증강. HP 0 되면 HP 2로 살아남 (1회)
class Revive extends Augment {
    // 부모 생성자 불러서 부활 정보 넘김 (1회 증강)
    public Revive() {
        super(AugmentManager.REVIVE, "부활", 3,
              "HP가 0이 되면 HP 2로 살아납니다. (최대 HP까지만, 1회 발동)", true, false);
    }

    // tryRevive 오버라이딩함.
    // 안 썼으면 HP 2로 살려주고 true (최대 HP는 안 넘게)
    @Override
    public boolean tryRevive(GameManager gm, Player owner) {
        // 아직 안 썼을때만 부활
        if (isAvailable()) {
            owner.setHp(Math.min(2, owner.getMaxHp()));
            markUsed(owner);
            System.out.println("  >> [부활] " + owner.getName() + "이(가) HP " + owner.getHp() + "(으)로 부활했습니다!");
            return true;
        }
        return false;
    }
}

// Augment 클래스를 상속받음.
// 티어3 '마지막 탄환' 증강. 마지막 탄이 실탄으로 맞으면 바로 이김
class LastBullet extends Augment {
    // 부모 생성자 불러서 마지막 탄환 정보 넘김
    public LastBullet() {
        super(AugmentManager.LAST_BULLET, "마지막 탄환", 3,
              "탄창의 마지막 총알을 상대에게 쐈을 때 실탄이면 즉시 승리합니다.", false, false);
    }

    // isInstantWin 오버라이딩함.
    // 쏜 탄이 탄창 마지막 탄이면 true
    @Override
    public boolean isInstantWin(GameManager gm, Player owner) {
        return gm.isLastBullet();
    }
}

// Augment 클래스를 상속받음.
// 티어3 '무차별 난사' 증강. 두 명 다 실탄 데미지 +3
class Rampage extends Augment {
    // 부모 생성자 불러서 무차별 난사 정보 넘김 (즉시 발동)
    public Rampage() {
        super(AugmentManager.RAMPAGE, "무차별 난사", 3,
              "이번 게임 동안 모든 플레이어가 상대에게 쏜 실탄의 데미지가 3 증가합니다.", false, true);
    }

    // onAcquire 오버라이딩함.
    // 얻자마자 GameManager에 난사 효과 켬
    @Override
    public void onAcquire(GameManager gm, Player owner) {
        gm.activateRampage();
        System.out.println("  >> [무차별 난사] 이제 모든 플레이어의 실탄 데미지가 3 증가합니다!");
    }
}

// Augment 클래스를 상속받음.
// 티어3 '인생 역전' 증강. 나랑 상대 HP 바꿈
class LifeReversal extends Augment {
    // 부모 생성자 불러서 인생 역전 정보 넘김 (즉시 발동)
    public LifeReversal() {
        super(AugmentManager.LIFE_REVERSAL, "인생 역전", 3,
              "자신과 상대의 HP를 바꿉니다. (최대 HP 초과분은 버림)", false, true);
    }

    // onAcquire 오버라이딩함.
    // 내 HP 잠깐 저장해두고 상대랑 HP 바꾼 다음 결과 출력
    @Override
    public void onAcquire(GameManager gm, Player owner) {
        Player opponent = gm.getOpponent(owner);
        int myHp = owner.getHp();
        owner.setHp(opponent.getHp());
        opponent.setHp(myHp);
        System.out.println("  >> [인생 역전] HP가 바뀌었습니다! "
                + owner.getName() + ": " + owner.getHp() + " / " + opponent.getName() + ": " + opponent.getHp());
    }
}

// Augment 클래스를 상속받음.
// 티어3 '도박꾼' 증강. 두 명 증강 전부 랜덤으로 바꿈
class Gambler extends Augment {
    // 부모 생성자 불러서 도박꾼 정보 넘김 (즉시 발동)
    public Gambler() {
        super(AugmentManager.GAMBLER, "도박꾼", 3,
              "모든 플레이어의 모든 증강을 티어 상관없이 무작위로 바꿉니다.", false, true);
    }

    // onAcquire 오버라이딩함.
    // AugmentManager의 gamble() 불러서 증강 다 랜덤으로 바꿈
    @Override
    public void onAcquire(GameManager gm, Player owner) {
        System.out.println("  >> [도박꾼] 모든 플레이어의 증강이 무작위로 바뀝니다!");
        gm.getAugmentManager().gamble(gm);
    }
}

// ==================== Entity 클래스 ====================
// 플레이어 한 명 정보(닉네임, HP, 증강, 전적) 저장하는 Entity 클래스
class Player {
    public static final int MAX_AUGMENTS = 3;  // 증강 최대 3개까지 가질 수 있음
    public static final int START_HP = 5;  // 시작 HP 5

    private String name;  // 닉네임 (private이라 밖에서 못 건드림)
    private int hp;  // 지금 HP
    private int maxHp;  // 최대 HP (피의 대가 먹으면 줄어듦)
    private Augment[] augments;  // 가진 증강 담는 객체 배열 (3칸)
    private int augmentCount;  // 지금 가진 증강 개수
    private boolean[] consumed;  // 이미 써서 다시 못 뽑는 증강 체크하는 배열 (증강 번호별)
    private boolean extraTurn;  // 추가턴 있는지
    private int wins;  // 이긴 판 수

    // 닉네임 받아서 플레이어 만드는 생성자
    // 승리 0으로 시작하고 reset()으로 나머지 초기화
    public Player(String name) {
        this.name = name;
        this.wins = 0;
        reset();
    }

    // 새 게임 시작할때 HP, 증강, 추가턴 전부 초기화 (전적은 그대로)
    public void reset() {
        hp = START_HP;
        maxHp = START_HP;
        augments = new Augment[MAX_AUGMENTS];
        augmentCount = 0;
        consumed = new boolean[AugmentManager.TOTAL_AUGMENTS];
        extraTurn = false;
    }

    public String getName() { return name; }  // 닉네임 꺼내주는 getter
    public int getHp() { return hp; }  // 지금 HP 꺼내주는 getter
    public int getMaxHp() { return maxHp; }  // 최대 HP 꺼내주는 getter
    public int getAugmentCount() { return augmentCount; }  // 가진 증강 개수 꺼내주는 getter
    public int getWins() { return wins; }  // 이긴 판 수 꺼내주는 getter
    public boolean isDead() { return hp <= 0; }  // HP 0 이하면 죽은 거(true)

    public void addWin() { wins++; }  // 이긴 판 수 1 올림

    // HP 바꿈. 최대 HP 넘으면 최대 HP로 맞춤
    public void setHp(int hp) {
        this.hp = Math.min(hp, maxHp);
    }

    // HP 회복하고 실제로 얼마나 찼는지 돌려줌 (최대 HP까지만)
    public int heal(int amount) {
        int before = hp;
        hp = Math.min(hp + amount, maxHp);
        return hp - before;
    }

    // 데미지만큼 HP 깎음 (0 밑으로는 안 내려감)
    public void takeDamage(int amount) {
        hp -= amount;
        // HP가 0보다 작아지면 0으로 맞춤
        if (hp < 0) {
            hp = 0;
        }
    }

    // 최대 HP 바꿈 (최소 1). 지금 HP가 넘치면 깎음
    public void changeMaxHp(int amount) {
        maxHp += amount;
        // 최대 HP는 1 밑으로 안 내려가게
        if (maxHp < 1) {
            maxHp = 1;
        }
        // 지금 HP가 최대 HP보다 크면 최대 HP로 맞춤
        if (hp > maxHp) {
            hp = maxHp;
        }
    }

    // index번째 증강 꺼내줌
    public Augment getAugment(int index) {
        return augments[index];
    }

    // 증강 3칸 다 찼으면 true
    public boolean isAugmentFull() {
        return augmentCount >= MAX_AUGMENTS;
    }

    // 빈칸에 증강 넣고 개수 1 올림. 꽉 찼으면 false
    public boolean addAugment(Augment augment) {
        // 꽉 찼으면 안 넣고 false
        if (isAugmentFull()) {
            return false;
        }
        augments[augmentCount] = augment;
        augmentCount++;
        return true;
    }

    // 가진 증강 전부 비움 (도박꾼 쓸때)
    public void clearAugments() {
        augments = new Augment[MAX_AUGMENTS];
        augmentCount = 0;
    }

    // 그 번호 증강 갖고 있으면 true
    public boolean hasAugment(int id) {
        // 가진 증강 하나씩 확인
        for (int i = 0; i < augmentCount; i++) {
            // 번호 같으면 갖고 있는 거니까 true
            if (augments[i].getId() == id) {
                return true;
            }
        }
        return false;
    }

    // 그 번호 증강 썼다고 체크
    public void markConsumed(int id) {
        consumed[id] = true;
    }

    // 그 번호 증강 썼는지 알려줌
    public boolean isConsumed(int id) {
        return consumed[id];
    }

    public void giveExtraTurn() { extraTurn = true; }  // 추가턴 줌

    // 추가턴 있으면 쓰고 true, 없으면 false
    public boolean useExtraTurn() {
        // 추가턴 있으면 없애고 true
        if (extraTurn) {
            extraTurn = false;
            return true;
        }
        return false;
    }

    // 가진 증강을 "이름1, 이름2" 이렇게 한 줄로 만들어줌
    public String getAugmentListText() {
        // 증강 없으면 "없음"
        if (augmentCount == 0) {
            return "없음";
        }
        String text = "";
        // 증강 하나씩 이어 붙임
        for (int i = 0; i < augmentCount; i++) {
            // 두 번째부터는 앞에 쉼표 붙임
            if (i > 0) {
                text += ", ";
            }
            text += augments[i].toString();
        }
        return text;
    }

    // HP를 ♥♡ 막대랑 숫자로 보여줌
    public String getHpBar() {
        String bar = "";
        // 최대 HP만큼 돌면서 남은 HP는 ♥, 나머지는 ♡
        for (int i = 0; i < maxHp; i++) {
            bar += (i < hp) ? "♥" : "♡";
        }
        return bar + " (" + hp + "/" + maxHp + ")";
    }
}

// ==================== 증강 관리 Manager ====================
// 증강 만들고, 후보 뽑고, 도박꾼 교체까지 하는 Manager 클래스
class AugmentManager {
    // 증강 15개 번호 (0~14). createAugment랑 배열 칸 번호로 씀
    public static final int EMERGENCY_HEAL = 0;
    public static final int ONLY_ONE = 1;
    public static final int MISTAKE = 2;
    public static final int RELOADING = 3;
    public static final int SLOW_STARTER = 4;
    public static final int BULLY_THE_WEAK = 5;
    public static final int BLOOD_PRICE = 6;
    public static final int EXTRA_ATTACK = 7;
    public static final int DIVINE_SHIELD = 8;
    public static final int INSURANCE = 9;
    public static final int REVIVE = 10;
    public static final int LAST_BULLET = 11;
    public static final int RAMPAGE = 12;
    public static final int LIFE_REVERSAL = 13;
    public static final int GAMBLER = 14;
    public static final int TOTAL_AUGMENTS = 15;  // 증강 전체 개수 15

    public static final int CHOICE_COUNT = 3;  // 증강 고를때 보여주는 후보 개수 3
    private static final int[] TIER_WEIGHT = {0, 60, 30, 10};  // 티어별 나올 확률 (티어1 60, 티어2 30, 티어3 10). 티어 번호랑 칸 맞추려고 0번은 비워둠

    private Augment[] catalog;  // 증강 15개 전부 담아둔 객체 배열 (티어, 설명 볼때 씀)
    private Random random;  // 랜덤 뽑기용

    // Random 받아서 저장하고 증강 15개 만들어서 catalog에 넣는 생성자
    public AugmentManager(Random random) {
        this.random = random;
        this.catalog = new Augment[TOTAL_AUGMENTS];
        // 0~14번 증강 하나씩 만들어서 넣음
        for (int i = 0; i < TOTAL_AUGMENTS; i++) {
            catalog[i] = createAugment(i);
        }
    }

    // 번호에 맞는 증강 객체 새로 만들어줌
    // 없는 번호면 IllegalArgumentException 예외 던짐
    public Augment createAugment(int id) {
        // 번호마다 다른 증강 클래스로 만듦
        switch (id) {
            case EMERGENCY_HEAL: return new EmergencyHeal();
            case ONLY_ONE:       return new OnlyOne();
            case MISTAKE:        return new Mistake();
            case RELOADING:      return new Reloading();
            case SLOW_STARTER:   return new SlowStarter();
            case BULLY_THE_WEAK: return new BullyTheWeak();
            case BLOOD_PRICE:    return new BloodPrice();
            case EXTRA_ATTACK:   return new ExtraAttack();
            case DIVINE_SHIELD:  return new DivineShield();
            case INSURANCE:      return new Insurance();
            case REVIVE:         return new Revive();
            case LAST_BULLET:    return new LastBullet();
            case RAMPAGE:        return new Rampage();
            case LIFE_REVERSAL:  return new LifeReversal();
            case GAMBLER:        return new Gambler();
            default: throw new IllegalArgumentException("존재하지 않는 증강 번호: " + id);
        }
    }

    // 이미 갖고 있거나 쓴 증강은 빼고, 티어 확률대로 최대 3개 안 겹치게 뽑아줌
    public Augment[] drawChoices(GameManager gm, Player player) {
        boolean[] candidate = new boolean[TOTAL_AUGMENTS];
        int candidateCount = 0;
        // 15개 중에 뽑을 수 있는 애들 체크 (갖고 있는 거, 쓴 거, 이미 켜진 난사는 빼고)
        for (int i = 0; i < TOTAL_AUGMENTS; i++) {
            boolean blocked = player.hasAugment(i) || player.isConsumed(i)
                    || (i == RAMPAGE && gm.isRampageActive());
            // 안 막혔으면 후보로 체크하고 개수 셈
            if (!blocked) {
                candidate[i] = true;
                candidateCount++;
            }
        }

        int pickCount = Math.min(CHOICE_COUNT, candidateCount);
        Augment[] choices = new Augment[pickCount];

        // 후보 하나씩 뽑음 (최대 3번)
        for (int n = 0; n < pickCount; n++) {
            int totalWeight = 0;
            // 남은 후보들 확률 다 더함
            for (int i = 0; i < TOTAL_AUGMENTS; i++) {
                // 후보인 것만 확률 더함
                if (candidate[i]) {
                    totalWeight += TIER_WEIGHT[catalog[i].getTier()];
                }
            }
            int roll = random.nextInt(totalWeight);
            // 랜덤 값에서 확률 빼가면서 뽑힐 증강 찾음
            for (int i = 0; i < TOTAL_AUGMENTS; i++) {
                // 후보 아니면 넘어감
                if (!candidate[i]) {
                    continue;
                }
                roll -= TIER_WEIGHT[catalog[i].getTier()];
                // 0 밑으로 떨어지면 그 증강 뽑고, 안 겹치게 후보에서 뺌
                if (roll < 0) {
                    choices[n] = createAugment(i);
                    candidate[i] = false;
                    break;
                }
            }
        }
        return choices;
    }

    // 도박꾼 효과. 두 명 증강을 원래 개수만큼 랜덤으로 바꿈 (즉시 발동 증강은 제외)
    public void gamble(GameManager gm) {
        Player[] players = gm.getPlayers();
        // 플레이어 두 명 다 바꿈
        for (int p = 0; p < players.length; p++) {
            Player player = players[p];
            int count = player.getAugmentCount();

            // 원래 증강 하나씩 없애는 처리 (피의 대가 원래대로 돌려놓으려고)
            for (int i = 0; i < count; i++) {
                player.getAugment(i).onRemove(gm, player);
            }
            player.clearAugments();

            boolean[] picked = new boolean[TOTAL_AUGMENTS];
            // 원래 개수만큼 새 증강 뽑아서 넣음
            for (int n = 0; n < count; n++) {
                int id;
                // 랜덤 번호 뽑음 (조건 맞을때까지 다시)
                do {
                    id = random.nextInt(TOTAL_AUGMENTS);
                } while (picked[id] || catalog[id].isInstant());  // 이미 뽑았거나 즉시 발동 증강이면 다시 뽑음
                picked[id] = true;

                Augment newAugment = createAugment(id);
                player.addAugment(newAugment);
                newAugment.onAcquire(gm, player);
            }
            System.out.println("  >> " + player.getName() + "의 새 증강: " + player.getAugmentListText());
        }
    }

    // 게임 설명 화면에서 티어별로 증강 이름이랑 설명 전부 보여줌
    public void printAllAugments() {
        // 티어 1부터 3까지
        for (int tier = 1; tier <= 3; tier++) {
            System.out.println("  [티어" + tier + "]");
            // 증강 전부 확인
            for (int i = 0; i < TOTAL_AUGMENTS; i++) {
                // 지금 티어 증강만 출력
                if (catalog[i].getTier() == tier) {
                    System.out.println("   - " + catalog[i].getName() + " : " + catalog[i].getDescription());
                }
            }
        }
    }
}

// ==================== 게임 진행 Manager ====================
// 한 판 진행(라운드, 탄창, 턴, 쏘기, 승패) 전부 관리하는 Manager 클래스
class GameManager {
    public static final int MIN_BULLETS = 4;  // 한 라운드 최소 탄 수 4발
    public static final int MAX_BULLETS = 8;  // 한 라운드 최대 탄 수 8발

    private Player[] players;  // 플레이어 두 명 담은 객체 배열
    private AugmentManager augmentManager;  // 증강 뽑기 담당
    private Scanner scanner;  // 키보드 입력 받는 Scanner
    private Random random;  // 탄창 섞을때 쓰는 Random

    private int turnIndex;  // 지금 누구 차례인지 (0 아니면 1)
    private int round;  // 지금 몇 라운드인지
    private boolean[] chamber;  // 탄창 (true면 실탄, false면 가짜탄)
    private int chamberPos;  // 다음에 나갈 탄 위치
    private boolean rampageActive;  // 무차별 난사 켜졌는지
    private boolean extraTurnNow;  // 지금 추가턴인지
    private Player winner;  // 이긴 사람 (null이면 아직 게임중)

    // 플레이어 배열, Scanner, Random 받아서 저장하고 AugmentManager 만드는 생성자
    public GameManager(Player[] players, Scanner scanner, Random random) {
        this.players = players;
        this.scanner = scanner;
        this.random = random;
        this.augmentManager = new AugmentManager(random);
    }

    public Player[] getPlayers() { return players; }  // 플레이어 배열 꺼내주는 getter
    public AugmentManager getAugmentManager() { return augmentManager; }  // AugmentManager 꺼내주는 getter (도박꾼이 씀)
    public int getRound() { return round; }  // 지금 라운드 꺼내주는 getter (슬로우 스타터가 씀)
    public boolean isRampageActive() { return rampageActive; }  // 난사 켜졌는지 알려주는 getter
    public boolean isExtraTurnNow() { return extraTurnNow; }  // 지금 추가턴인지 알려주는 getter (추가 공격이 씀)
    public void activateRampage() { rampageActive = true; }  // 무차별 난사 켬

    // 지금 쏠 탄이 탄창 마지막 탄이면 true
    public boolean isLastBullet() {
        return chamberPos == chamber.length - 1;
    }

    // 넘겨받은 플레이어의 상대 꺼내줌
    public Player getOpponent(Player player) {
        return (players[0] == player) ? players[1] : players[0];
    }

    // 한 판 전체 진행. 선턴 번호 받아서 시작하고 진 사람 번호 돌려줌
    public int play(int firstIndex) {
        // 두 명 다 초기화
        for (int i = 0; i < players.length; i++) {
            players[i].reset();
        }
        round = 0;
        rampageActive = false;
        winner = null;
        turnIndex = firstIndex;

        System.out.println();
        System.out.println("★ 선턴: " + players[turnIndex].getName());
        startNewRound();

        extraTurnNow = false;
        // 이긴 사람 나올때까지 턴 반복
        while (winner == null) {
            Player current = players[turnIndex];
            printStatus(current);
            playTurn(current);

            // 이긴 사람 나왔으면 끝냄
            if (winner != null) {
                break;
            }
            // 탄 다 썼으면 재장전하고 새 라운드
            if (chamberPos >= chamber.length) {
                System.out.println();
                System.out.println("탄창이 비었습니다. 재장전합니다!");
                startNewRound();
            }

            // 추가턴 있으면 같은 사람 한 번 더, 없으면 상대 차례로 넘김
            if (current.useExtraTurn()) {
                extraTurnNow = true;
                System.out.println("  >> " + current.getName() + "의 추가턴!");
            } else {
                extraTurnNow = false;
                turnIndex = 1 - turnIndex;
            }
        }

        Player loser = getOpponent(winner);
        winner.addWin();
        System.out.println();
        System.out.println("==============================");
        System.out.println("  승리: " + winner.getName() + "!");
        System.out.println("  전적  " + players[0].getName() + " " + players[0].getWins()
                + " : " + players[1].getWins() + " " + players[1].getName());
        System.out.println("==============================");
        return (players[0] == loser) ? 0 : 1;
    }

    // 라운드 1 올리고, 리로딩! 발동시키고, 4~8발 랜덤으로 넣고 섞은 다음 실탄/가짜탄 개수 알려줌
    private void startNewRound() {
        round++;
        // 두 번째 라운드부터 (재장전할때만)
        if (round > 1) {
            // 두 명 증강 확인
            for (int p = 0; p < players.length; p++) {
                // 증강마다 onReload 불러줌 (리로딩! 발동)
                for (int i = 0; i < players[p].getAugmentCount(); i++) {
                    players[p].getAugment(i).onReload(this, players[p]);
                }
            }
        }

        int size = MIN_BULLETS + random.nextInt(MAX_BULLETS - MIN_BULLETS + 1);
        int liveCount = 1 + random.nextInt(size - 1);
        chamber = new boolean[size];
        // 실탄 개수만큼 앞칸부터 실탄으로 채움
        for (int i = 0; i < liveCount; i++) {
            chamber[i] = true;
        }
        // 뒤에서부터 랜덤 자리랑 바꿔서 탄 순서 섞음
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            boolean temp = chamber[i];
            chamber[i] = chamber[j];
            chamber[j] = temp;
        }
        chamberPos = 0;

        System.out.println();
        System.out.println("========== " + round + "라운드 ==========");
        System.out.println("  장전된 탄: 실탄 " + liveCount + "발 / 가짜탄 " + (size - liveCount) + "발 (순서는 비밀)");
    }

    // 아직 안 쏜 탄 중에 실탄(또는 가짜탄)이 몇 개인지 셈
    private int countRemaining(boolean live) {
        int count = 0;
        // 안 쏜 탄만 확인
        for (int i = chamberPos; i < chamber.length; i++) {
            // 찾는 탄이면 개수 1 올림
            if (chamber[i] == live) {
                count++;
            }
        }
        return count;
    }

    // 라운드, 남은 탄, 두 명 HP랑 증강 화면에 보여줌
    private void printStatus(Player current) {
        System.out.println();
        System.out.println("------------------------------------------");
        System.out.println(" " + round + "라운드 | 남은 탄: 실탄 " + countRemaining(true)
                + " / 가짜탄 " + countRemaining(false)
                + (rampageActive ? " | 무차별 난사 발동 중" : ""));
        // 두 명 정보 출력 (지금 차례는 ▶ 표시)
        for (int i = 0; i < players.length; i++) {
            Player p = players[i];
            System.out.println(" " + (p == current ? "▶ " : "  ") + p.getName() + "  " + p.getHpBar());
            System.out.println("     증강: " + p.getAugmentListText());
        }
        System.out.println("------------------------------------------");
    }

    // 1.상대한테 쏘기 2.나한테 쏘기 3.증강 설명 중에 고르게 함
    private void playTurn(Player current) {
        Player opponent = getOpponent(current);
        // 쏘는 거 고를때까지 반복 (3번은 설명만 보고 다시 고름)
        while (true) {
            System.out.println(current.getName() + "의 차례" + (extraTurnNow ? " (추가턴)" : ""));
            System.out.println("  1. 상대에게 쏜다   2. 나에게 쏜다   3. 증강 설명 보기");
            int choice = InputHelper.readInt(scanner, "선택 > ", 1, 3);
            // 1이면 상대 쏘기, 2면 나 쏘기, 3이면 증강 설명
            if (choice == 1) {
                shootOpponent(current, opponent);
                return;
            } else if (choice == 2) {
                shootSelf(current);
                return;
            } else {
                printAugmentDetails(current);
                printAugmentDetails(opponent);
            }
        }
    }

    // 플레이어가 가진 증강 이름이랑 설명 보여줌
    private void printAugmentDetails(Player player) {
        System.out.println("  [" + player.getName() + "의 증강]");
        // 증강 없으면 "없음"
        if (player.getAugmentCount() == 0) {
            System.out.println("   - 없음");
        }
        // 증강 하나씩 출력
        for (int i = 0; i < player.getAugmentCount(); i++) {
            Augment a = player.getAugment(i);
            System.out.println("   - " + a + " : " + a.getDescription());
        }
    }

    // 탄 하나 쏘고 다음 칸으로 넘김. 실탄이면 true
    private boolean fireBullet() {
        boolean live = chamber[chamberPos];
        chamberPos++;
        return live;
    }

    // 상대한테 쏘기. 가짜탄 처리 → 마지막 탄환 체크 → 데미지 계산 → 보호막 체크 → 데미지 주고 죽었는지 확인
    private void shootOpponent(Player shooter, Player target) {
        System.out.println();
        System.out.println(shooter.getName() + "이(가) " + target.getName() + "에게 방아쇠를 당깁니다... 탕!");
        boolean last = isLastBullet();
        boolean live = fireBullet();

        // 가짜탄이면 실수 같은 증강 발동시키고 턴 끝
        if (!live) {
            System.out.println("  찰칵. 가짜탄입니다.");
            // 쏜 사람 증강마다 onBlankToOpponent 불러줌
            for (int i = 0; i < shooter.getAugmentCount(); i++) {
                shooter.getAugment(i).onBlankToOpponent(this, shooter);
            }
            return;
        }

        System.out.println("  실탄입니다!");

        // 마지막 탄이었으면 마지막 탄환 증강 있는지 확인
        if (last) {
            // 쏜 사람 증강 하나씩 확인
            for (int i = 0; i < shooter.getAugmentCount(); i++) {
                // 즉시 승리 증강이면 상대 HP 0 만들고 이김
                if (shooter.getAugment(i).isInstantWin(this, shooter)) {
                    System.out.println("  >> [마지막 탄환] 마지막 실탄 명중! 즉시 승리합니다!");
                    target.takeDamage(target.getHp());
                    winner = shooter;
                    return;
                }
            }
        }

        int damage = calculateDamage(shooter, target);
        // 쏜 사람 증강마다 onLiveToOpponent 불러줌 (실수 효과 씀)
        for (int i = 0; i < shooter.getAugmentCount(); i++) {
            shooter.getAugment(i).onLiveToOpponent(this, shooter);
        }

        // 맞는 사람 증강 중에 막아주는 거 있는지 확인
        for (int i = 0; i < target.getAugmentCount(); i++) {
            // 보호막이 막았으면 데미지 없이 끝
            if (target.getAugment(i).blockDamage(this, target)) {
                return;
            }
        }

        target.takeDamage(damage);
        System.out.println("  " + target.getName() + "이(가) " + damage + "의 피해를 입었습니다.");
        checkDeath(target, shooter);
    }

    // 실탄 데미지 계산. 기본 1 + 난사 3 + 쏜 사람 증강 추가 데미지
    private int calculateDamage(Player shooter, Player target) {
        int damage = 1;
        // 난사 켜져있으면 +3
        if (rampageActive) {
            damage += 3;
        }
        // 쏜 사람 증강마다 추가 데미지 더함 (다형성)
        for (int i = 0; i < shooter.getAugmentCount(); i++) {
            damage += shooter.getAugment(i).getBonusDamage(this, shooter, target);
        }
        return damage;
    }

    // 나한테 쏘기. 실탄이면 1 데미지(보험 발동), 가짜탄이면 증강 얻거나 추가턴
    private void shootSelf(Player shooter) {
        System.out.println();
        System.out.println(shooter.getName() + "이(가) 자신에게 방아쇠를 당깁니다... 탕!");
        boolean live = fireBullet();

        // 실탄이면 1 데미지 입고 죽었는지 확인
        if (live) {
            System.out.println("  실탄입니다!");
            shooter.takeDamage(1);
            System.out.println("  " + shooter.getName() + "이(가) 1의 피해를 입었습니다.");
            // 살아있으면 보험 같은 증강 발동
            if (!shooter.isDead()) {
                // 증강마다 onSelfLiveHit 불러줌
                for (int i = 0; i < shooter.getAugmentCount(); i++) {
                    shooter.getAugment(i).onSelfLiveHit(this, shooter);
                }
            }
            checkDeath(shooter, getOpponent(shooter));
            return;
        }

        System.out.println("  찰칵. 가짜탄입니다! 증강을 획득합니다.");
        // 증강 3개 꽉 찼으면 대신 추가턴 줌
        if (shooter.isAugmentFull()) {
            System.out.println("  >> 증강 슬롯이 가득 찼습니다. 대신 추가턴을 획득합니다!");
            shooter.giveExtraTurn();
            return;
        }
        chooseAugment(shooter);
    }

    // 증강 후보 뽑아서 보여주고 하나 고르게 함
    private void chooseAugment(Player player) {
        Augment[] choices = augmentManager.drawChoices(this, player);
        // 얻을 수 있는 증강 없으면 알려주고 끝
        if (choices.length == 0) {
            System.out.println("  >> 획득할 수 있는 증강이 없습니다.");
            return;
        }

        System.out.println();
        System.out.println("  [증강 선택] 하나를 고르세요.");
        // 후보 증강 번호랑 같이 출력
        for (int i = 0; i < choices.length; i++) {
            System.out.println("   " + (i + 1) + ". " + choices[i] + " - " + choices[i].getDescription());
        }
        int pick = InputHelper.readInt(scanner, "선택 > ", 1, choices.length);
        Augment selected = choices[pick - 1];
        giveAugment(player, selected);
    }

    // 증강 줌. 즉시 발동이면 슬롯에 안 넣고 바로 쓰고, 나머지는 슬롯에 넣음
    private void giveAugment(Player player, Augment augment) {
        System.out.println("  >> " + player.getName() + "이(가) [" + augment.getName() + "] 증강을 얻었습니다!");
        // 즉시 발동 증강이면 썼다고 기록만 하고 바로 효과 발동
        if (augment.isInstant()) {
            player.markConsumed(augment.getId());
            augment.onAcquire(this, player);
        } else {
            player.addAugment(augment);
            augment.onAcquire(this, player);
        }
    }

    // HP 0인지 보고, 부활 시도하고, 안 되면 상대가 이긴 걸로 함
    private void checkDeath(Player victim, Player other) {
        // 아직 살아있으면 아무것도 안 함
        if (!victim.isDead()) {
            return;
        }
        // 죽은 사람 증강 중에 부활 있는지 찾음
        for (int i = 0; i < victim.getAugmentCount(); i++) {
            // 부활하면 게임 계속
            if (victim.getAugment(i).tryRevive(this, victim)) {
                return;
            }
        }
        System.out.println("  " + victim.getName() + "이(가) 쓰러졌습니다...");
        winner = other;
    }
}

// ==================== 입력 처리 ====================
// 입력 안전하게 받아주는 도우미 클래스 (예외처리 담당)
class InputHelper {
    // min~max 사이 숫자 입력받아서 돌려줌
    // 잘못 치면 예외 잡아서 다시 입력받음
    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        // 제대로 된 숫자 칠때까지 반복
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            // 숫자로 바꾸고 범위 확인 (예외 날 수 있는 부분)
            try {
                int value = Integer.parseInt(line);
                // 범위 벗어나면 InvalidChoiceException 예외 던짐
                if (value < min || value > max) {
                    throw new InvalidChoiceException(min + "~" + max + " 사이의 번호를 입력하세요.");
                }
                return value;
            // 숫자 말고 글자 치면 NumberFormatException 잡아서 알려줌
            } catch (NumberFormatException e) {
                System.out.println("  ! 숫자만 입력하세요.");
            // 범위 밖 번호면 InvalidChoiceException 잡아서 메세지 출력
            } catch (InvalidChoiceException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    // 빈칸 아닌 닉네임 입력받아서 돌려줌
    public static String readName(Scanner scanner, String prompt) {
        // 닉네임 제대로 칠때까지 반복
        while (true) {
            System.out.print(prompt);
            String name = scanner.nextLine().trim();
            // 빈칸 아니면 닉네임 돌려줌
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("  ! 닉네임을 입력하세요.");
        }
    }
}

// ==================== 메인 ====================
// 프로그램 시작하는 클래스. main에서 메인 메뉴 돌림
public class BuckshotGame {
    // 메인 메뉴(게임 시작, 게임 설명, 종료) 반복
    // 진 사람 기억해뒀다가 다음 판 선턴으로 줌
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();
        Player[] players = null;
        int lastLoser = -1;

        // 종료(3번) 고를때까지 메뉴 반복
        while (true) {
            System.out.println();
            System.out.println("==============================");
            System.out.println("      증강 러시안 룰렛");
            System.out.println("==============================");
            System.out.println("  1. 게임 시작");
            System.out.println("  2. 게임 설명");
            System.out.println("  3. 종료");
            int menu = InputHelper.readInt(scanner, "선택 > ", 1, 3);

            // 게임 시작 고르면 플레이어 정하고 GameManager로 한 판 돌림
            if (menu == 1) {
                boolean newPlayers = true;
                // 전에 하던 플레이어 있으면 계속할지 물어봄
                if (players != null) {
                    System.out.println("이전 플레이어(" + players[0].getName() + ", " + players[1].getName() + ")로 계속할까요?");
                    System.out.println("  1. 예   2. 아니오 (새 플레이어)");
                    newPlayers = InputHelper.readInt(scanner, "선택 > ", 1, 2) == 2;
                }
                // 새 플레이어면 닉네임 받아서 Player 만들고 전적 초기화
                if (newPlayers) {
                    players = new Player[2];
                    // 두 명 닉네임 받아서 객체 배열에 저장
                    for (int i = 0; i < players.length; i++) {
                        players[i] = new Player(InputHelper.readName(scanner, "플레이어" + (i + 1) + " 닉네임 > "));
                    }
                    lastLoser = -1;
                }

                int first = (lastLoser == -1) ? random.nextInt(2) : lastLoser;
                GameManager game = new GameManager(players, scanner, random);
                lastLoser = game.play(first);
            } else if (menu == 2) {
                printRules(new AugmentManager(random));
            } else {
                System.out.println("게임을 종료합니다.");
                break;
            }
        }
        scanner.close();
    }

    // 게임 규칙이랑 증강 목록 전부 보여줌
    private static void printRules(AugmentManager augmentManager) {
        System.out.println();
        System.out.println("========== 게임 설명 ==========");
        System.out.println("- 로컬 1대1 턴제 게임입니다. 두 플레이어 모두 HP 5로 시작합니다.");
        System.out.println("- 첫 판의 선턴은 무작위이고, 재경기부터는 이전 판에서 진 플레이어가 먼저 시작합니다.");
        System.out.println("- 라운드마다 4~8발이 장전되며, 실탄과 가짜탄의 개수만 알려줍니다.");
        System.out.println("- 자기 차례에는 상대에게 쏘거나 자신에게 쏠 수 있습니다.");
        System.out.println("   · 상대에게 쏨: 실탄이면 상대에게 피해, 가짜탄이면 그냥 턴 종료");
        System.out.println("   · 자신에게 쏨: 실탄이면 자신이 1 피해, 가짜탄이면 증강 획득");
        System.out.println("- 증강은 3개 중 1개를 고르며, 최대 3개까지 보유합니다.");
        System.out.println("   · 슬롯이 가득 찬 상태에서 증강을 얻으면 대신 추가턴을 얻습니다.");
        System.out.println("   · 티어가 높을수록 등장 확률이 낮습니다. (티어1 60 : 티어2 30 : 티어3 10)");
        System.out.println("- 탄을 모두 쓰면 재장전 후 다음 라운드가 시작됩니다.");
        System.out.println("- 상대의 HP를 0으로 만들면 승리합니다.");
        System.out.println();
        System.out.println("========== 증강 목록 ==========");
        augmentManager.printAllAugments();
    }
}
