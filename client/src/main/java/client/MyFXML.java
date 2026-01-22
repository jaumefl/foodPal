/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ResourceBundle;

import com.google.inject.Injector;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Builder;
import javafx.util.BuilderFactory;
import javafx.util.Callback;
import javafx.util.Pair;

public class MyFXML {

    private Injector injector;

    public MyFXML(Injector injector) {
        this.injector = injector;
    }

    public <T> Pair<T, Parent> load(Class<T> c, String language, String... parts) {
        try {
            //Use a resourceBundle to change language of UI, the resource used depends on language in params
            ResourceBundle bundle = ResourceBundle.getBundle("UIResources");
            bundle = switch (language) {
                case "en" -> ResourceBundle.getBundle("UIResources_en");
                case "nl" -> ResourceBundle.getBundle("UIResources_nl");
                case "de" -> ResourceBundle.getBundle("UIResources_de");
                case "ro" -> ResourceBundle.getBundle("UIResources_ro");
                default -> bundle;
            };

            var loader = new FXMLLoader(getLocation(parts), null, null, new MyFactory(), StandardCharsets.UTF_8);
            loader.setControllerFactory(type -> injector.getInstance(type));
            loader.setResources(bundle);    //Must be put as separate method due to functional requirements

            Parent parent = loader.load();
            T ctrl = loader.getController();
            return new Pair<>(ctrl, parent);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private URL getLocation(String... parts) {

        var path = Path.of("", parts).toString();
        URL url = MyFXML.class.getClassLoader().getResource(path);

        if (url == null) {
            throw new RuntimeException("FXML NOT FOUND: " + path);
        }

        return url;
    }

    private class MyFactory implements BuilderFactory, Callback<Class<?>, Object> {

        @Override
        @SuppressWarnings("rawtypes")
        public Builder<?> getBuilder(Class<?> type) {
            return new Builder() {
                @Override
                public Object build() {
                    return injector.getInstance(type);
                }
            };
        }

        @Override
        public Object call(Class<?> type) {
            return injector.getInstance(type);
        }
    }
}