package br.com.fiap.gitdash.github;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class GitHubController {

    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/")
    public String getUserInfo(Model model,
                              @RegisteredOAuth2AuthorizedClient("github") OAuth2AuthorizedClient authorizedClient,
                              @AuthenticationPrincipal OAuth2User oauth2User) {

        // Token para consumir a API do GitHub no service
        String tokenValue = authorizedClient.getAccessToken().getTokenValue();
        List<RepositoryInfo> repos = gitHubService.getUserRepositories(tokenValue);

        // Atributos do usuário autenticado vindos do provedor (GitHub)
        Map<String, Object> attr = oauth2User.getAttributes();
        String name = Optional.ofNullable((String) attr.get("name"))
                              .orElse((String) attr.get("login"));
        String avatarUrl = (String) attr.get("avatar_url");
        String profileUrl = (String) attr.get("html_url");

        // Envia tudo para a view
        model.addAttribute("repos", repos);
        model.addAttribute("userName", name);
        model.addAttribute("avatarUrl", avatarUrl);
        model.addAttribute("profileUrl", profileUrl);

        // View: templates/user.html
        return "user";
    }
}
