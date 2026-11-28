package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.Servo;

public class Hood {
    Servo hoodServo;
    public double position;

    public enum HoodPosition {
        MAX(0.55),
        MIN(0.0);
        //Numbers go here
        private final double value;
        HoodPosition(double m_value) {
            value = m_value;
        }
    }

    public Hood(Servo m_hoodServo) {
        hoodServo = m_hoodServo;
    }

    public void setPosition(HoodPosition hoodPosition) {
        hoodServo.setPosition(hoodPosition.value);
    }

    public void setPosition(double m_position){
        position = m_position;
        if (position > HoodPosition.MAX.value) {
            position = HoodPosition.MAX.value;
        } else if (position < HoodPosition.MIN.value) {
            position = HoodPosition.MIN.value;
        }
        hoodServo.setPosition(position);
    }

    public void autoSetPosition(double m_distance) {
        double tempPosition = (-0.009303 * m_distance) + 0.53792;

        setPosition(tempPosition);
    }
}
