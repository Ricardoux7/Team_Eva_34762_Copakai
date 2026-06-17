package org.ftc6448.opmode;

//importacion de librerias
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "TeleOp_Decode_Kai", group = "Linear Opmode")
public class TeleOpMode extends LinearOpMode {

    //agradecimientos especiales
    //Kalena Lugo

    //DECLARACION DE VARIABLES
    private DcMotor leftFront = null; // motor izquierdo
    private DcMotor rightFront = null; //motor derecho
    private CRServo servoShooter1 = null; //servo de disparo1
    private CRServo servoShooter2 = null; //servo de disparo2
    private DcMotor intakeMotor = null; //motor de sistema intake
    private DcMotor shooterMotor = null; // Ruedas para lanzar los Artifacts a la meta alta

    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Inicializando Robot...");
        telemetry.update();

        // Mapeo del Hardware (El device name debe coincidir con el de //        intakeMotor = hardwareMap.get(DcMotor.class, "mR");la Driver Station)
        leftFront = hardwareMap.get(DcMotor.class, "mi");
        rightFront = hardwareMap.get(DcMotor.class, "md");
        shooterMotor = hardwareMap.get(DcMotor.class, "mc");
        servoShooter1 = hardwareMap.get(CRServo.class, "s1");
        servoShooter2 = hardwareMap.get(CRServo.class, "s2");




        // Inversión de motores según la orientación física del chasis
        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);

        // Comportamiento al soltar los joysticks (Freno para mayor precisión en DECODE)
        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "¡Listo para la Copa Ka'i! Esperando inicio...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // ==========================================
            // CONTROLADOR 1: CHASIS MECANUM (Movimiento)
            // ==========================================
            double y = -gamepad1.left_stick_y; // Avance y retroceso
            double x = gamepad1.left_stick_x * 0.5; // Desplazamiento lateral (corrección por fricción)
            double rx = gamepad1.right_stick_x; // Rotación sobre su propio eje
            boolean intake = gamepad1.a; //para recoger las pelotas

            // Denominador para normalizar los valores de potencia entre -1.0 y 1.0
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            // Modo lento opcional para apuntar con precisión presionando el gatillo izquierdo
            if (gamepad1.left_trigger > 0.3) {
                leftFront.setPower(frontLeftPower * 0.3);
                rightFront.setPower(frontRightPower * 0.3);

            } else {
                leftFront.setPower(frontLeftPower);
                rightFront.setPower(frontRightPower);
            }

            /*if (gamepad1.a){

                intakeMotor.setPower(1.0);
                servoShooter1.setPower(1.0);
                servoShooter2.setPower(1.0);

            } else{
                servoShooter1.setPower(0);
                servoShooter2.setPower(0);
            }*/

            if (gamepad1.a) {
                // Inicia el giro infinito al pulsar A (1.0 es velocidad máxima)
                intakeMotor.setPower(1.0);
                servoShooter1.setPower(-1.0);
                servoShooter2.setPower(1.0);
            } else{
                // Detiene el giro por completo una vez se suelta el A
                intakeMotor.setPower(0.0);
                servoShooter1.setPower(0.0);
                servoShooter2.setPower(0.0);
            }






            // Si tienes dos servos para la rueda
            /*else {
                servoShooter1.setPower(0.0); // Se queda "fijo" (detenido)
                servoShooter2.setPower(0.0);
            }*/

            // ==========================================
            // CONTROLADOR 2: MECANISMOS (DECODE)
            // ==========================================

            // Sistema de Recolección (Intake)
            // Presionar 'A' succiona las esferas, 'B' las expulsa en caso de atasco o exceso


            // Sistema de Lanzamiento (Shooter / Actuador)
            // Con el gatillo derecho aceleramos progresivamente el motor de disparo para la meta de 38.75 pulgadas
            if (gamepad1.right_trigger > 0.1) {
                shooterMotor.setPower(-gamepad1.right_trigger);
            } else {
                shooterMotor.setPower(0.0);
            }

            // Telemetría en pantalla para monitorear el rendimiento en tiempo real
            telemetry.addData("Status", "Corriendo");
            telemetry.addData("Motor Chasis (LF/RF)", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Shooter Potencia", shooterMotor.getPower());
            telemetry.update();
        }
    }
}
