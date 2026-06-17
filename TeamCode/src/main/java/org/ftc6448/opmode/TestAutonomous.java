import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="Control Servo Continuo", group="Linear Opmode")
public class MiServoContinuo extends LinearOpMode {

    // Declaramos el objeto como CRServo
    private CRServo miServoContinuo;

    @Override
    public void runOpMode() {
        // Obtenemos el servo del hardwareMap (asegúrate que el nombre coincida con tu configuración)
        miServoContinuo = hardwareMap.get(CRServo.class, "servo_nombre");

        waitForStart();

        while (opModeIsActive()) {
            // Control por mando (Gamepad)
            // gamepad1.left_stick_y va de -1 a 1
            double potencia = gamepad1.left_stick_y;

            // Enviamos la potencia al servo
            // 1.0 = giro a máxima velocidad
            // 0.0 = detenido
            // -1.0 = giro a máxima velocidad en sentido contrario
            miServoContinuo.setPower(potencia);

            telemetry.addData("Potencia del Servo", potencia);
            telemetry.update();
        }
    }
}