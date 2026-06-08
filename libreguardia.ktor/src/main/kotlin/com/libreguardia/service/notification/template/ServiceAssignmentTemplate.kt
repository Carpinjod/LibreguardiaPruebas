package com.libreguardia.service.notification.template

fun serviceAssignmentTemplate(coverTeacherName: String, date: String, startTime: String, endTime: String): String = """
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Servicio de cobertura asignado</title>
</head>
<body style="margin: 0; padding: 0; background-color: #f4f4f7; font-family: Arial, Helvetica, sans-serif;">
    <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="background-color: #f4f4f7; padding: 20px 0;">
        <tr>
            <td align="center">
                <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);">
                    <!-- Header -->
                    <tr>
                        <td align="center" style="background-color: #1a56db; padding: 30px 40px;">
                            <h1 style="margin: 0; color: #ffffff; font-size: 24px; font-weight: 600;">LibreGuardia</h1>
                        </td>
                    </tr>
                    <!-- Body -->
                    <tr>
                        <td style="padding: 30px 40px;">
                            <h2 style="margin: 0 0 20px 0; color: #1f2937; font-size: 20px; font-weight: 600;">Servicio de cobertura asignado</h2>
                            <p style="margin: 0 0 16px 0; color: #4b5563; font-size: 15px; line-height: 1.6;">Hola <strong>$coverTeacherName</strong>,</p>
                            <p style="margin: 0 0 16px 0; color: #4b5563; font-size: 15px; line-height: 1.6;">Se te ha asignado un servicio de cobertura con los siguientes detalles:</p>
                            <!-- Assignment details box -->
                            <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0" style="margin: 20px 0;">
                                <tr>
                                    <td style="background-color: #f0f5ff; border-radius: 6px; padding: 20px; border-left: 4px solid #1a56db;">
                                        <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0">
                                            <tr>
                                                <td style="padding: 6px 0;">
                                                    <span style="color: #6b7280; font-size: 13px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Fecha</span><br />
                                                    <span style="color: #1f2937; font-size: 15px; font-weight: 500;">$date</span>
                                                </td>
                                            </tr>
                                            <tr>
                                                <td style="padding: 6px 0; border-top: 1px solid #e5e7eb;">
                                                    <span style="color: #6b7280; font-size: 13px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px;">Horario</span><br />
                                                    <span style="color: #1f2937; font-size: 15px; font-weight: 500;">$startTime – $endTime</span>
                                                </td>
                                            </tr>
                                        </table>
                                    </td>
                                </tr>
                            </table>
                            <p style="margin: 0 0 16px 0; color: #4b5563; font-size: 15px; line-height: 1.6;">Puedes consultar más información accediendo a la aplicación.</p>
                        </td>
                    </tr>
                    <!-- Footer -->
                    <tr>
                        <td style="padding: 20px 40px; background-color: #f9fafb; border-top: 1px solid #e5e7eb;">
                            <p style="margin: 0; color: #9ca3af; font-size: 13px; text-align: center;">Este correo ha sido generado automáticamente por LibreGuardia. No respondas a este mensaje.</p>
                        </td>
                    </tr>
                </table>
            </td>
        </tr>
    </table>
</body>
</html>
""".trimIndent()
