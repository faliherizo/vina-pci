<#-- ST-55 (ADR 0055) : copie du login.ftl de keycloak.v2 (Keycloak 26.8.2), à laquelle s'ajoute le défi anti-robot (B.10.19).
     Ajouts, délimités par « défi anti-robot » : avertissement sans JavaScript, champ caché de la réponse portant le défi,
     zone d'état annoncée (role="status"). À reprendre à chaque montée de version de Keycloak (diff avec le gabarit parent). -->
<#import "template.ftl" as layout>
<#import "field.ftl" as field>
<#import "buttons.ftl" as buttons>
<#import "social-providers.ftl" as identityProviders>
<#import "passkeys.ftl" as passkeys>
<@layout.registrationLayout displayMessage=!messagesPerField.existsError('username','password') displayInfo=realm.password && realm.registrationAllowed && !registrationDisabled??; section>
<!-- template: login.ftl (pci) -->

    <#if section = "header">
        ${msg("loginAccountTitle")}
    <#elseif section = "form">
        <div id="kc-form">
          <div id="kc-form-wrapper">
            <#if realm.password>
                <#-- défi anti-robot : sans JavaScript, le défi ne peut pas être résolu ; le serveur refusera la connexion. -->
                <#if defiAntiRobot??>
                    <noscript>
                        <div id="pci-defi-sans-javascript" class="${properties.kcAlertClass!} pf-m-warning">
                            <p class="${properties.kcAlertTitleClass!}">${msg("defiAntiRobotSansJavascript")}</p>
                        </div>
                    </noscript>
                </#if>
                <form id="kc-form-login" class="${properties.kcFormClass!}" onsubmit="login.disabled = true; return true;" action="${url.loginAction}" method="post" novalidate="novalidate">
                    <#if !usernameHidden??>
                        <#assign label>
                            <#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("email")}</#if>
                        </#assign>
                        <@field.input name="username" label=label error=messagesPerField.getFirstError('username','password')
                            autofocus=true autocomplete="${(enableWebAuthnConditionalUI?has_content)?then('username webauthn', 'username')}" value=login.username!'' />
                        <@field.password name="password" label=msg("password") error="" forgotPassword=realm.resetPasswordAllowed autofocus=usernameHidden?? autocomplete="current-password">
                            <#if realm.rememberMe && !usernameHidden??>
                                <@field.checkbox name="rememberMe" label=msg("rememberMe") value=login.rememberMe?? />
                            </#if>
                        </@field.password>
                    <#else>
                        <@field.password name="password" label=msg("password") forgotPassword=realm.resetPasswordAllowed autofocus=usernameHidden?? autocomplete="current-password">
                            <#if realm.rememberMe && !usernameHidden??>
                                <@field.checkbox name="rememberMe" label=msg("rememberMe") value=login.rememberMe?? />
                            </#if>
                        </@field.password>
                    </#if>

                    <input type="hidden" id="id-hidden-input" name="credentialId" <#if auth.selectedCredential?has_content>value="${auth.selectedCredential}"</#if>/>
                    <#-- défi anti-robot : résolu en arrière-plan par js/defi-anti-robot.js, sans casse-tête ni test cognitif (WCAG 2.2, 3.3.8). -->
                    <#if defiAntiRobot??>
                        <input type="hidden" id="pci-defi-reponse" name="defiAntiRobot" value=""
                               data-algorithme="${defiAntiRobot.algorithme}" data-sel="${defiAntiRobot.sel}"
                               data-empreinte="${defiAntiRobot.empreinte}" data-borne="${defiAntiRobot.borne}"
                               data-message-en-cours="${msg("defiAntiRobotEnCours")}"
                               data-message-termine="${msg("defiAntiRobotTermine")}"
                               data-message-impossible="${msg("defiAntiRobotImpossible")}"/>
                        <p id="pci-defi-etat" class="${properties.kcFormHelperTextClass!}" role="status" aria-live="polite"></p>
                    </#if>
                    <@buttons.loginButton />
                </form>
            </#if>
            </div>
        </div>
        <@passkeys.conditionalUIData />
    <#elseif section = "socialProviders" >
        <#if realm.password && social.providers?? && social.providers?has_content>
            <@identityProviders.show social=social/>
        </#if>
    <#elseif section = "info" >
        <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
            <div id="kc-registration-container">
                <div id="kc-registration">
                    <span>${msg("noAccount")} <a href="${url.registrationUrl}">${msg("doRegister")}</a></span>
                </div>
            </div>
        </#if>
    </#if>

</@layout.registrationLayout>
