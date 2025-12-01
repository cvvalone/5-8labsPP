
package credit.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class FlexOptions {
    public boolean earlyRepayment;
    public boolean lineIncrease;

    public FlexOptions() {}

    public FlexOptions(boolean earlyRepayment, boolean lineIncrease) {
        this.earlyRepayment = earlyRepayment;
        this.lineIncrease = lineIncrease;
    }

    @Override
    public String toString() {
        return (earlyRepayment || lineIncrease)
                ? String.format("Гнучкість[дострокове=%s, лінія=%s]",
                earlyRepayment ? "так" : "ні",
                lineIncrease ? "так" : "ні")
                : "Гнучкість[стандарт]";
    }
}
